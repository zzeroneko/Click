import { useEffect, useState } from "react";
import { BsXLg, BsBookmarkHeart } from "react-icons/bs";
import "../../assets/style-sheet/Header.css";
import { useAuth } from "../../hook/useContexts";
import axios from "axios";
import useNav from "../../hook/useNav";

const Header = () => {
  const { go } = useNav();
  const { user } = useAuth();
  const [categories, setCategories] = useState([]);
  const [genders, setGenders] = useState([]);

  useEffect(() => {
    axios.get("/api/categories").then(res => {
      setCategories(Array.isArray(res.data) ? res.data : []);
    });
    axios.get("/api/genders").then(res => {
      setGenders(Array.isArray(res.data) ? res.data : []);
    });
  }, []);

  useEffect(() => {
    // Change header style on scroll
    // 스크롤 시 header에 className 추가 함수
    function toggleScrolled() {
      const selectBody = document.querySelector("header");
      window.scrollY > 50
        ? selectBody.classList.add("scrolled")
        : selectBody.classList.remove("scrolled");
    }

    // Change logo on scroll
    // 스크롤 시 로고 변경 함수
    function changeLogo() {
      const selectLogo = document.querySelector(".header-logo svg text");
      window.scrollY > 50
        ? selectLogo?.setAttribute("fill", "black")
        : selectLogo?.setAttribute("fill", "white");
    }

    window.addEventListener("scroll", toggleScrolled);
    window.addEventListener("scroll", changeLogo);

    // 실행
    return () => {
      window.removeEventListener("scroll", toggleScrolled);
      window.removeEventListener("scroll", changeLogo);
    };
  }, []);

  // 사이드 메뉴 열고 닫기 함수
  function toggleMenu() {
    
  console.log(genders);

    const sideNav = document.querySelector(".side-menu-list");
    sideNav?.classList.toggle("active");

    // Reset sub-menus and icons when closing the side menu
    // 사이드 메뉴 닫을 때 서브 메뉴와 아이콘 초기화

    const subMenus = sideNav.querySelectorAll(".sub-menu");
    subMenus.forEach((el) => el.classList.remove("drop-ul"));

    const arrowPaths = sideNav.querySelectorAll(".path-1, .path-2");
    const path2 =
      "M3.204 5h9.592L8 10.481zm-.753.659 4.796 5.48a1 1 0 0 0 1.506 0l4.796-5.48c.566-.647.106-1.659-.753-1.659H3.204a1 1 0 0 0-.753 1.659";

    arrowPaths.forEach((e) => e.setAttribute("d", path2));
  }

  useEffect(() => {
    // Close side menu when clicking outside
    // 사이드 메뉴 외부 클릭 시 닫기 함수
    function closeMenu(e) {
      const sideNav = document.querySelector(".side-menu-list");
      if (!sideNav) return;

      const clickedOutside = !sideNav.contains(e.target);
      const clickedMenuIcon = e.target.closest(".header-menu-icon");

      if (clickedOutside && !clickedMenuIcon) {
        sideNav.classList.remove("active");
      }
    }

    document.addEventListener("click", closeMenu);

    return () => {
      document.removeEventListener("click", closeMenu);
    };
  }, []);

  // Drop sub-menu and change icon
  // 서브 메뉴 드롭 함수
  function drop(num) {
    const subMenu = document.querySelector(`.side-menu-list .sub-menu-${num}`);
    const path = document.querySelector(`.side-menu-list .path-${num}`);

    if (!subMenu) return;
    subMenu.classList.toggle("drop-ul");

    changeIcon(path);
  }

  // Change icon when clicking on the drop-down
  // 아이콘 변경 함수
  function changeIcon(e) {
    const path1 =
      "M3.204 11h9.592L8 5.519zm-.753-.659 4.796-5.48a1 1 0 0 1 1.506 0l4.796 5.48c.566.647.106 1.659-.753 1.659H3.204a1 1 0 0 1-.753-1.659";
    const path2 =
      "M3.204 5h9.592L8 10.481zm-.753.659 4.796 5.48a1 1 0 0 0 1.506 0l4.796-5.48c.566-.647.106-1.659-.753-1.659H3.204a1 1 0 0 0-.753 1.659";

    const path = e.getAttribute("d");

    if (path == path1) {
      e.setAttribute("d", path2);
    } else {
      e.setAttribute("d", path1);
    }
  }

  return (
    <header>
      <div className="header-container">
        <div className="header-menu">
          <ul className="menu-list">
            <li onClick={() => go(`/category/all#top`)}>ALL</li>
            {Array.isArray(genders) &&
              [...genders].sort((a, b) => a.id - b.id).map(gender => (
                <li key={gender.id} className="dropdown">
                  <span onClick={() => go(`/category/${gender.name.toLowerCase()}/outers#category`)}>{gender.name.toUpperCase()}</span>
                  <ul className="sub-menu">
                    {Array.isArray(categories) &&
                      [...categories].sort((a, b) => a.id - b.id).map(cat => (
                        <li key={cat.id} onClick={() => go(`/category/${gender.name.toLowerCase()}/${cat.name.toLowerCase()}#category`)}>{cat.name.toUpperCase()}</li>
                      ))}
                  </ul>
                </li>
              ))}
            <li onClick={() => go(`/category/new#top`)}>NEW</li>
          </ul>

          <div className="header-menu-icon" onClick={() => toggleMenu()}>
            <svg
              xmlns="http://www.w3.org/2000/svg"
              fill="currentColor"
              className="bi bi-list"
              viewBox="0 0 16 16"
              width="25"
              height="25"
            >
              <path
                fillRule="evenodd"
                d="M2.5 12a.5.5 0 0 1 .5-.5h10a.5.5 0 0 1 0 1H3a.5.5 0 0 1-.5-.5m0-4a.5.5 0 0 1 .5-.5h10a.5.5 0 0 1 0 1H3a.5.5 0 0 1-.5-.5m0-4a.5.5 0 0 1 .5-.5h10a.5.5 0 0 1 0 1H3a.5.5 0 0 1-.5-.5"
              />
            </svg>
          </div>
        </div>

        <div className="header-logo" onClick={() => go("/#top")}>
            CLICK!
        </div>

        <div className="header-menu">
          <BsBookmarkHeart onClick={() => go("/mypage/wishlist")} />
          <svg
            xmlns="http://www.w3.org/2000/svg"
            onClick={() => go("/mypage/cart")}
            fill="currentColor"
            className="bi bi-cart"
            viewBox="0 0 16 16"
            width="25"
            height="25"
          >
            <path
              fillRule="evenodd"
              d="M10.5 3.5a2.5 2.5 0 0 0-5 0V4h5zm1 0V4H15v10a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V4h3.5v-.5a3.5 3.5 0 1 1 7 0M14 14V5H2v9a1 1 0 0 0 1 1h10a1 1 0 0 0 1-1M8 7.993c1.664-1.711 5.825 1.283 0 5.132-5.825-3.85-1.664-6.843 0-5.132"
            />
          </svg>
          <svg
            xmlns="http://www.w3.org/2000/svg"
            onClick={() => go(user && user.username ? "/mypage/profile" : "/login")}
            fill="currentColor"
            className="bi bi-person"
            viewBox="0 0 16 16"
            width="25"
            height="25"
          >
            <path d="M8 8a3 3 0 1 0 0-6 3 3 0 0 0 0 6m2-3a2 2 0 1 1-4 0 2 2 0 0 1 4 0m4 8c0 1-1 1-1 1H3s-1 0-1-1 1-4 6-4 6 3 6 4m-1-.004c-.001-.246-.154-.986-.832-1.664C11.516 10.68 10.289 10 8 10s-3.516.68-4.168 1.332c-.678.678-.83 1.418-.832 1.664z" />
          </svg>
          <svg
            xmlns="http://www.w3.org/2000/svg"
            onClick={() => go("/search")}
            fill="currentColor"
            className="bi bi-search-heart"
            viewBox="0 0 16 16"
            width="25"
            height="25"
          >
            <path d="M6.5 4.482c1.664-1.673 5.825 1.254 0 5.018-5.825-3.764-1.664-6.69 0-5.018" />
            <path d="M13 6.5a6.47 6.47 0 0 1-1.258 3.844q.06.044.115.098l3.85 3.85a1 1 0 0 1-1.414 1.415l-3.85-3.85a1 1 0 0 1-.1-.115h.002A6.5 6.5 0 1 1 13 6.5M6.5 12a5.5 5.5 0 1 0 0-11 5.5 5.5 0 0 0 0 11" />
          </svg>
        </div>
      </div>

      {/* Side Menu */}
      <ul className="side-menu-list">
        <div className="title">
          <h2 onClick={() => go("/#top")}>CLICK!</h2>
          <BsXLg onClick={() => toggleMenu()} />
        </div>
        <li onClick={() => go(`/category/all#top`)}>ALL</li>
        {Array.isArray(genders) && [...genders].sort((a, b) => a.id - b.id).map((gender, idx) => (
          <li key={gender.id} className="dropdown">
            <span onClick={() => go(`/category/${gender.name.toLowerCase()}/outers#category`)}>
              {gender.name.toUpperCase()}
            </span>
            <svg
              xmlns="http://www.w3.org/2000/svg"
              onClick={() => drop(idx + 1)}
              width="16"
              height="16"
              fill="currentColor"
              className={`bi bi-caret-down-${idx + 1}`}
              viewBox="0 0 16 16"
            >
              <path
                className={`path-${idx + 1}`}
                d="M3.204 5h9.592L8 10.481zm-.753.659 4.796 5.48a1 1 0 0 0 1.506 0l4.796-5.48c.566-.647.106-1.659-.753-1.659H3.204a1 1 0 0 0-.753 1.659"
              />
            </svg>
            <ul className={`sub-menu sub-menu-${idx + 1}`}>
              {Array.isArray(categories) && [...categories].sort((a, b) => a.id - b.id).map(cat => (
                <li key={cat.id} onClick={() => go(`/category/${gender.name.toLowerCase()}/${cat.name.toLowerCase()}#category`)}>
                  {cat.name.toUpperCase()}
                </li>
              ))}
            </ul>
          </li>
        ))}
        <li onClick={() => go(`/category/new#top`)}>NEW</li>
      </ul>
    </header>
  );
};

export default Header;