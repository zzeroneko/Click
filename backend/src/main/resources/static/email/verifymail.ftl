<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8" />
    <title>Verify Mail</title>
    <style>
        body {
            margin: 0;
            padding: 0;
            background-color: #f4f4f4;
        }
        .email-container {
            padding: 20px;
            font-family: Arial, sans-serif;
            background-color: #f4f4f4;
        }
        .content {
            max-width: 480px;
            margin: auto;
            background-color: #ffffff;
            padding: 30px;
            border-radius: 10px;
            border: 1px solid #dddddd;
            box-shadow: 0 0 8px rgba(0, 0, 0, 0.05);
        }
        .title {
            font-size: 22px;
            font-weight: bold;
            color: #333333;
            margin-bottom: 16px;
        }
        .message {
            font-size: 15px;
            color: #555555;
            margin-bottom: 24px;
        }
        .code-box {
            text-align: center;
            font-size: 32px;
            font-weight: bold;
            color: #0077cc;
            letter-spacing: 4px;
            margin: 20px 0;
        }
        .footer {
            font-size: 12px;
            text-align: center;
            color: #999999;
            margin-top: 30px;
        }
        .logo {
            text-align: center;
            margin-bottom: 20px;
        }
    </style>
</head>
<body>
    <div class="email-container">
        <div class="content">
            <div class="title">이메일 인증 안내</div>
            <div class="message">
                안녕하세요!<br />
                아래 인증 코드를 입력하셔서 회원가입을 완료해 주세요.<br />
                해당 코드는 <strong>10분 동안</strong>만 유효합니다.
            </div>
            <div class="code-box">${code}</div>
            <div class="footer">
                본 메일은 발신전용입니다. 문의는 웹사이트를 통해 전달해 주세요.<br />
                ⓒ 2025 Click Web Shopping. All rights reserved.
            </div>
        </div>
    </div>
</body>
</html>
