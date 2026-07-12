import { useEffect, useState } from "react";
import { BsChevronUp } from "react-icons/bs";
import styles from "../../assets/style-sheet/Button.module.css";

const ScrollToTopButton= ()=> {
    const [isVisible, setIsVisible]= useState(false);

    useEffect(()=> {
        const handleScroll= ()=> {
        const scrollTop= window.scrollY || document.documentElement.scrollTop;
        setIsVisible(scrollTop > 300);
        };

        window.addEventListener("scroll", handleScroll);
        return ( ()=> window.removeEventListener("scroll", handleScroll) );
    }, []);

    const scrollToTop= ()=> {
        window.scrollTo( {top: 0, behavior: "smooth" } );
    };

    return (
        isVisible && (
        <button className={styles.top} onClick={scrollToTop} aria-label="Scroll to top">
            <BsChevronUp />
        </button>
        )
    );
};

export default ScrollToTopButton;