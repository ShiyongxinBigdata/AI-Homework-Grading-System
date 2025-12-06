from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from paddleocr import PaddleOCR
import os
import logging
import shutil
import uuid

# 初始化日志
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

app = FastAPI(title="AI Homework OCR Service")

# 确保临时目录存在
TEMP_DIR = "temp_images"
if not os.path.exists(TEMP_DIR):
    os.makedirs(TEMP_DIR)

# 初始化 PaddleOCR
logger.info("Initializing PaddleOCR...")
try:
    # 新版 PaddleOCR 使用 show_log=False 减少日志
    ocr = PaddleOCR(lang="ch", show_log=False)
    logger.info("PaddleOCR initialized successfully!")
except Exception as e:
    logger.error(f"Failed to init PaddleOCR: {e}")
    raise e

class OcrRequest(BaseModel):
    image_paths: list[str]

@app.post("/ocr/batch")
async def ocr_batch(request: OcrRequest):
    """
    批量识别图片文字 (通过临时文件解决中文路径问题)
    """
    results = []
    
    for path in request.image_paths:
        temp_path = None
        if not os.path.exists(path):
            results.append(f"[Error: 文件不存在 {path}]")
            continue
            
        try:
            logger.info(f"Processing: {path}")
            
            # 1. 创建临时英文路径副本
            ext = os.path.splitext(path)[1]
            if not ext: ext = ".png"
            temp_filename = f"{uuid.uuid4()}{ext}"
            temp_path = os.path.join(TEMP_DIR, temp_filename)
            
            # 复制文件 (shutil 支持中文路径)
            shutil.copy(path, temp_path)
            
            # 获取绝对路径传给 OCR
            abs_temp_path = os.path.abspath(temp_path)

            # 2. 调用 OCR (传入纯英文路径)
            result = ocr.ocr(abs_temp_path)
            
            page_text = ""
            if result:
                texts = []
                
                # 新版 PaddleOCR 返回格式: [{'rec_texts': [...], 'rec_scores': [...], ...}, ...]
                # 每个元素是一个字典，代表一页
                for page_result in result:
                    if isinstance(page_result, dict):
                        # 新版字典格式
                        rec_texts = page_result.get('rec_texts', [])
                        rec_scores = page_result.get('rec_scores', [])
                        
                        logger.info(f"Found {len(rec_texts)} text lines")
                        
                        for i, text in enumerate(rec_texts):
                            score = rec_scores[i] if i < len(rec_scores) else 1.0
                            if score > 0.5 and text.strip():
                                texts.append(str(text))
                    
                    elif isinstance(page_result, (list, tuple)):
                        # 旧版列表格式: [[box, (text, score)], ...]
                        for line in page_result:
                            try:
                                if isinstance(line, (list, tuple)) and len(line) >= 2:
                                    text_info = line[1]
                                    if isinstance(text_info, (list, tuple)) and len(text_info) >= 2:
                                        text = text_info[0]
                                        score = text_info[1]
                                    else:
                                        text = str(text_info)
                                        score = 1.0
                                    
                                    if score > 0.5 and str(text).strip():
                                        texts.append(str(text))
                            except Exception as e:
                                logger.warning(f"Parse line error: {e}")
                                continue
                
                page_text = "\n".join(texts)
                logger.info(f"Extracted ({len(texts)} lines): {page_text[:200] if page_text else 'empty'}...")
            
            if not page_text.strip():
                logger.warning(f"No text found in {path}")
                page_text = "[No text detected]"
            
            results.append(page_text)
            
        except Exception as e:
            logger.error(f"OCR Error for {path}: {e}")
            import traceback
            traceback.print_exc() # 打印完整堆栈
            results.append(f"[OCR Error: {str(e)}]")
        
        finally:
            # 清理临时文件
            if temp_path and os.path.exists(temp_path):
                try:
                    os.remove(temp_path)
                except:
                    pass

    full_text = "\n\n--- Page Break ---\n\n".join(results)
    
    return {
        "code": 200,
        "data": full_text
    }

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)
