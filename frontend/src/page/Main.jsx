import "../assets/style-sheet/Main.css";
import backgroundImage from "../assets/main-image/background-main.png";
import ScrollToHashElement from "../component/ui/ScrollToHashElement";
import { useEffect, useState } from "react";
import { fetchNotices } from "../api/Api";

const NoticeModal = ({ notices, current, onPrev, onNext, onClose, onHideToday }) => {
  const notice = notices[current];
  return (
    <div style={{
      position: 'fixed', top: 0, left: 0, width: '100vw', height: '100vh',
      background: 'rgba(0,0,0,0.4)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 9999
    }}>
      <div style={{
        background: '#fff', borderRadius: 12, padding: 32, minWidth: 320, maxWidth: 480, boxShadow: '0 8px 32px #0002', position: 'relative'
      }}>
        <h2 style={{marginTop: 0}}>{notice.title}</h2>
        <div style={{whiteSpace: 'pre-line', margin: '1rem 0'}}>{notice.content}</div>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: 24 }}>
          <div>
            <button onClick={onPrev} disabled={current === 0} style={{marginRight: 8}}>&lt;</button>
            <button onClick={onNext} disabled={current === notices.length - 1}>&gt;</button>
          </div>
          <div>
            <button onClick={onHideToday} style={{marginRight: 8}}>오늘 하루 보지 않기</button>
            <button onClick={onClose}>닫기</button>
          </div>
        </div>
        <div style={{ position: 'absolute', top: 12, right: 24, fontSize: 13, color: '#888' }}>
          {current + 1} / {notices.length}
        </div>
      </div>
    </div>
  );
};

const Main = () => {
  const [notices, setNotices] = useState([]);
  const [showModal, setShowModal] = useState(false);
  const [current, setCurrent] = useState(0);

  useEffect(() => {
    // 오늘 하루 보지 않기 체크
    const today = new Date().toISOString().slice(0, 10);
    if (localStorage.getItem('hideNoticeDate') === today) return;
    fetchNotices().then(data => {
      if (Array.isArray(data) && data.length > 0) {
        setNotices(data);
        setShowModal(true);
      }
    }).catch(console.error);
  }, []);

  const handleHideToday = () => {
    const today = new Date().toISOString().slice(0, 10);
    localStorage.setItem('hideNoticeDate', today);
    setShowModal(false);
  };

  return (
    <div>
      <ScrollToHashElement />
      <div id="top" className="main-container">
        <img
          className="main-background"
          src={backgroundImage}
          alt="Main Background"
        />
        <div className="main-content">
          <h1>Welcome to Our Store</h1>
          <p>Discover the latest trends and exclusive offers.</p>
          <button className="shop-now-button">Shop Now</button>
        </div>
      </div>
      {showModal && notices.length > 0 && (
        <NoticeModal
          notices={notices}
          current={current}
          onPrev={() => setCurrent(c => Math.max(0, c - 1))}
          onNext={() => setCurrent(c => Math.min(notices.length - 1, c + 1))}
          onClose={() => setShowModal(false)}
          onHideToday={handleHideToday}
        />
      )}
    </div>
  );
};

export default Main;
