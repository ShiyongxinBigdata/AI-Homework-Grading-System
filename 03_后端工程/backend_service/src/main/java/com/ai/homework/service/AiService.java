package com.ai.homework.service;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AiService {

    @Value("${app.ai.deepseek.api-key}")
    private String apiKey;

    @Value("${app.ai.deepseek.base-url}")
    private String baseUrl;

    /**
     * 调用 DeepSeek 进行作业批改（默认鼓励型风格）
     */
    public String evaluate(String question, String standardAnswer, String studentAnswer) {
        return evaluate(question, standardAnswer, studentAnswer, "encouraging");
    }
    
    /**
     * 调用 DeepSeek 进行作业批改
     * @param question 题目内容
     * @param standardAnswer 参考答案
     * @param studentAnswer 学生答案 (OCR后的文本)
     * @param commentStyle 评语风格: encouraging(鼓励型), strict(严格型), neutral(中性型)
     * @return 批改结果 (JSON字符串)
     */
    public String evaluate(String question, String standardAnswer, String studentAnswer, String commentStyle) {
        String url = baseUrl + "/chat/completions";

        // 根据评语风格生成不同的指导语
        String styleGuide = getStyleGuide(commentStyle);

        // 构造 Prompt（考虑 OCR 识别误差）
        String prompt = String.format("""
                你是一位经验丰富的专业课老师。请根据以下信息对学生的作业进行批改：
                
                【题目】：%s
                【参考答案】：%s
                【学生答案】：%s
                
                ⚠️ 重要提示：学生答案可能来自 OCR 图片识别，存在以下常见识别错误，请在批改时智能容错：
                1. 字符误识别：如 "implements" 可能被识别为 "imp lements" 或 "imp Le ments"
                2. 括号误识别：如 "run()" 可能被识别为 "runO" 或 "run O"
                3. 符号误识别：中英文标点可能混淆（如中文括号、分号）
                4. 空格问题：单词间可能出现多余空格或缺少空格
                5. 数字字母混淆：如 "0" 和 "O"、"1" 和 "l"、"rn" 和 "m"
                
                请基于代码的**实际逻辑和结构**进行评判，而不是纠结于 OCR 可能造成的表面文字错误。
                如果能看出学生的代码逻辑是正确的，即使有 OCR 识别导致的"伪错误"，也应该给予较高分数。
                
                📝 评语风格要求：
                %s
                
                请输出 JSON 格式的批改结果，包含以下字段：
                - score (0-100的整数，基于代码逻辑正确性评分)
                - comment (评语，指出代码的优缺点，需符合上述评语风格要求)
                - diagnosis (思维诊断，分析学生对知识点的掌握程度)
                - suggestions (改进建议)
                
                只返回 JSON，不要包含 Markdown 代码块标记。
                """, question, standardAnswer, studentAnswer, styleGuide);

        // 构造请求体
        Map<String, Object> body = new HashMap<>();
        body.put("model", "deepseek-chat");
        body.put("messages", new Object[]{
                new HashMap<String, String>() {{
                    put("role", "system");
                    put("content", "You are a helpful assistant that outputs JSON.");
                }},
                new HashMap<String, String>() {{
                    put("role", "user");
                    put("content", prompt);
                }}
        });
        body.put("stream", false);

        // 发送请求 (设置超时时间为3分钟，AI生成可能较慢)
        String responseBody = HttpRequest.post(url)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .body(JSONUtil.toJsonStr(body))
                .timeout(180000) // 3分钟超时
                .execute()
                .body();

        // 解析响应
        try {
            JSONObject json = JSONUtil.parseObj(responseBody);
            String content = json.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getStr("content");
            
            // 清理可能的 Markdown 标记
            content = content.replace("```json", "").replace("```", "").trim();
            return content;
        } catch (Exception e) {
            return "{\"error\": \"AI调用失败: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * 根据评语风格返回对应的指导语
     */
    private String getStyleGuide(String style) {
        switch (style) {
            case "strict":
                return """
                    【严格型】请采用严格、直接的评价方式：
                    - 直接指出所有存在的问题，不回避错误
                    - 评分标准严格，扣分点要清晰明确
                    - 语气专业客观，就事论事
                    - 明确指出需要改进的地方，不留情面
                    - 对错误给出严肃的警示和纠正""";
            case "neutral":
                return """
                    【中性型】请采用客观、平衡的评价方式：
                    - 客观陈述作业的优点和缺点
                    - 评分公正合理，有理有据
                    - 语气平和中立，不偏不倚
                    - 既肯定做得好的地方，也指出需要改进之处
                    - 给出建设性的改进建议""";
            case "encouraging":
            default:
                return """
                    【鼓励型】请采用温和、鼓励的评价方式：
                    - 首先肯定学生的努力和做得好的地方
                    - 用温和的语气指出可以改进的地方
                    - 多使用鼓励性的词汇，如"不错"、"继续加油"、"很有进步"
                    - 将错误描述为"成长的机会"而非"失败"
                    - 结尾给予积极的期望和鼓励""";
        }
    }
}

