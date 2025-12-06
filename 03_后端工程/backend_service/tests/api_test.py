import requests
import json
import sys

BASE_URL = "http://localhost:8900/api"

def print_result(name, success, msg=""):
    status = "✅ PASS" if success else "❌ FAIL"
    print(f"[{status}] {name} {msg}")
    if not success:
        sys.exit(1)

def test_login():
    print("\n--- Testing Auth ---")
    url = f"{BASE_URL}/auth/login"
    
    # 1. 错误密码测试
    payload = {"username": "teacher01", "password": "wrong_password"}
    try:
        res = requests.post(url, json=payload)
        data = res.json()
        print_result("Login with wrong password", data['code'] != 200, f"(Code: {data.get('code')})")
    except Exception as e:
        print_result("Login connection", False, str(e))

    # 2. 正确密码测试
    payload = {"username": "teacher01", "password": "123456"}
    res = requests.post(url, json=payload)
    data = res.json()
    
    if data['code'] == 200 and data['data']['token']:
        print_result("Login success", True)
        return data['data']['token'], data['data']['userId']
    else:
        print_result("Login success", False, f"Response: {data}")
        return None, None

def test_user_info(token):
    print("\n--- Testing User Info ---")
    url = f"{BASE_URL}/user/info"
    headers = {"satoken": token} # Header key 必须与 application.yml 配置一致
    
    try:
        res = requests.get(url, headers=headers)
        data = res.json()
        if data['code'] == 200:
            user = data['data']
            print_result("Get Info Success", True, f"User: {user['realName']} (Role: {user['role']})")
        else:
            print_result("Get Info Failed", False, str(data))
    except Exception as e:
        print_result("Get Info Exception", False, str(e))

def test_create_assignment(token):
    print("\n--- Testing Assignment API ---")
    url = f"{BASE_URL}/assignment/create"
    headers = {"satoken": token}
    
    payload = {
        "title": "测试作业 001",
        "description": "请完成第3章习题",
        "referenceAnswer": "答案是C",
        "scoringStandard": "{\"logic\": 40, \"result\": 60}"
    }
    
    try:
        res = requests.post(url, json=payload, headers=headers)
        data = res.json()
        if data['code'] == 200:
            assign_id = data['data']
            print_result("Create Assignment Success", True, f"ID: {assign_id}")
            return assign_id
        else:
            print_result("Create Assignment Failed", False, str(data))
            return None
    except Exception as e:
        print_result("Create Exception", False, str(e))
        return None

def test_student_flow(assign_id):
    print("\n--- Testing Student Flow ---")
    
    # 1. 学生登录
    print("[Student] Logging in...")
    url = f"{BASE_URL}/auth/login"
    payload = {"username": "student01", "password": "123456"}
    res = requests.post(url, json=payload)
    data = res.json()
    if data['code'] != 200:
        print_result("Student Login", False, str(data))
        return
    
    token = data['data']['token']
    headers = {"satoken": token}
    print_result("Student Login", True)

    # 2. 上传图片 (模拟文件)
    print("[Student] Uploading image...")
    # 创建一个临时文件
    with open("test_image.txt", "w") as f:
        f.write("fake image content")
        
    url = f"{BASE_URL}/file/upload"
    files = {'file': ('test_image.txt', open('test_image.txt', 'rb'))}
    
    res = requests.post(url, headers=headers, files=files)
    data = res.json()
    if data['code'] == 200:
        img_url = data['data']
        print_result("Upload Image", True, f"URL: {img_url}")
    else:
        print_result("Upload Image", False, str(data))
        return

    # 3. 提交作业
    print("[Student] Submitting homework...")
    url = f"{BASE_URL}/submission/submit"
    payload = {
        "assignmentId": assign_id,
        "imageUrls": [img_url, img_url] # 模拟上传两张
    }
    res = requests.post(url, headers=headers, json=payload)
    data = res.json()
    
    if data['code'] == 200:
        sub_id = data['data']
        print_result("Submit Homework", True, f"Submission ID: {sub_id}")
        return sub_id
    else:
        print_result("Submit Homework", False, str(data))
        return None

def test_evaluation(teacher_token, submission_id):
    print("\n--- Testing AI Evaluation ---")
    url = f"{BASE_URL}/evaluation/auto/{submission_id}"
    headers = {"satoken": teacher_token}
    
    try:
        res = requests.post(url, headers=headers)
        data = res.json()
        if data['code'] == 200:
            eval_res = data['data']
            print_result("AI Evaluation", True)
            print(f"   Score: {eval_res.get('aiScore')}")
            # 字段名是 diagnosisReport
            report = eval_res.get('diagnosisReport')
            if report:
                print(f"   Analysis: {report[:100]}...") 
            else:
                print(f"   Analysis: None (Raw: {eval_res.get('rawAiResponse')})")
        else:
            print_result("AI Evaluation", False, str(data))
    except Exception as e:
        print_result("Evaluation Exception", False, str(e))

if __name__ == "__main__":
    # 1. 等待服务启动
    print("Starting API Tests...")
    
    try:
        # 老师流程
        token, user_id = test_login()
        assign_id = None
        submission_id = None
        
        if token:
            print(f"Got Teacher Token: {token[:10]}...")
            test_user_info(token)
            assign_id = test_create_assignment(token)
            
        # 学生流程 (如果有作业ID)
        if assign_id:
            submission_id = test_student_flow(assign_id)
            
        # 批改流程 (如果有提交ID)
        # 注意：test_student_flow 需要返回 submission_id
        if submission_id and token:
             test_evaluation(token, submission_id)
            
    except requests.exceptions.ConnectionError:
        print("❌ FAIL: Could not connect to server. Is it running on port 8900?")

