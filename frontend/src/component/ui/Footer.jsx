import { BsTwitterX, BsInstagram } from "react-icons/bs";
import "../../assets/style-sheet/Footer.css";
import useNav from "../../hook/useNav";

const Footer = () => {
  const { go } = useNav();
  return (
    <footer>
      <div className="footer-container">
        <div className="footer-brand" onClick={() => go("/#top")}>CLicK</div>
        <nav className="footer-links">
          <span onClick={() => go("/category/all")}>전체 상품</span>
          <span onClick={() => go("/category/women")}>여성</span>
          <span onClick={() => go("/category/men")}>남성</span>
          <span onClick={() => go("/search")}>검색</span>
        </nav>
        <div className="footer-social">
          <BsInstagram />
          <BsTwitterX />
        </div>
        <p className="footer-copy">&copy; {new Date().getFullYear()} CLicK. All rights reserved.</p>
      </div>
    </footer>
  );
};

export default Footer;