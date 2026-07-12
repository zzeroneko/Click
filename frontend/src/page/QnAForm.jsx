import { useState, useEffect } from "react";
import { api } from "../api/Api";

const QnaForm = ({ itemId, userId }) => {
  const [question, setQuestion] = useState("");
  const [isSecret, setIsSecret] = useState(false);
  const [submitted, setSubmitted] = useState(false);
  const [qnaList, setQnaList] = useState([]);

  // QnA 목록 불러오기
  useEffect(() => {
    api
      .get(`/qna?itemId=${itemId}`)
      .then((res) => setQnaList(Array.isArray(res.data) ? res.data : []))
      .catch(() => setQnaList([]));
  }, [itemId, submitted]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await api.post("/qna", {
        content: question,
        itemId,
        secret: isSecret,
      });
      setSubmitted(true);
      setQuestion("");
      setIsSecret(false);
      alert("QnA 등록 성공");
    } catch (err) {
      alert("QnA 등록 실패");
      console.error(err);
    }
  };

  // 비밀글이면 본인(userId)만 볼 수 있도록
  const canView = (qna) => !qna.secret || qna.userId === userId;

  return (
    <div style={{ padding: 30, fontFamily: "Segoe UI, sans-serif" }}>
      <h2>문의 등록</h2>
      <form onSubmit={handleSubmit} style={{ marginBottom: 30 }}>
        <textarea
          rows="5"
          value={question}
          onChange={(e) => setQuestion(e.target.value)}
          placeholder="문의 내용을 입력해주세요"
          style={{ width: "100%", padding: "10px", fontSize: "1rem" }}
          required
        />
        <div style={{ margin: "10px 0" }}>
          <label>
            <input
              type="checkbox"
              checked={isSecret}
              onChange={(e) => setIsSecret(e.target.checked)}
            />
            비밀글(본인만 볼 수 있음)
          </label>
        </div>
        <button type="submit" style={{ marginTop: "10px" }}>
          문의 제출
        </button>
      </form>

      <h3>이전 QnA</h3>
      <table style={{ width: "100%", borderCollapse: "collapse" }}>
        <thead>
          <tr>
            <th style={{ border: "1px solid #ddd", padding: 8 }}>작성자</th>
            <th style={{ border: "1px solid #ddd", padding: 8 }}>내용</th>
            <th style={{ border: "1px solid #ddd", padding: 8 }}>날짜</th>
          </tr>
        </thead>
        <tbody>
          {qnaList.filter(canView).map((qna) => (
            <tr key={qna.id}>
              <td style={{ border: "1px solid #ddd", padding: 8 }}>
                {qna.userName}
              </td>
              <td style={{ border: "1px solid #ddd", padding: 8 }}>
                {qna.secret ? (
                  <span style={{ color: "#888" }}>[비밀글]</span>
                ) : null}
                {qna.secret && qna.userId !== userId
                  ? "비밀글입니다."
                  : qna.content}
              </td>
              <td style={{ border: "1px solid #ddd", padding: 8 }}>
                {qna.createdAt}
              </td>
            </tr>
          ))}
          {qnaList.filter(canView).length === 0 && (
            <tr>
              <td colSpan={3} style={{ textAlign: "center", color: "#888" }}>
                등록된 QnA가 없습니다.
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  );
};

export default QnaForm;
