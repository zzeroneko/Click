import { useEffect } from "react";
import { useLocation } from "react-router-dom";

const ScrollToHashElement= ({instant= false})=> {
  const location= useLocation();
  const { hash }= location;

  useEffect(()=> {
    if (!hash) return;

    const id= hash.replace("#", "");
    const element= document.getElementById(id);

    if (!element) return;

    // 스크롤 및 해시 제거
    const scrollTimer= setTimeout(()=> {
      element.scrollIntoView({ behavior: instant? "auto": "smooth" });

      const clearHashTimer= setTimeout(()=> {
        const cleanUrl= window.location.pathname + window.location.search;
        window.history.replaceState(null, "", cleanUrl);
      }, 500);

      return (()=> clearTimeout(clearHashTimer));
    }, 100);

    return (()=> clearTimeout(scrollTimer));
  }, [hash, location.key, instant]); // key가 바뀌면 재실행

  return null;
};

export default ScrollToHashElement;
