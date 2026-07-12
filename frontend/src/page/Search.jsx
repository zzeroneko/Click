import styles from "../assets/style-sheet/Search.module.css";
import { useState } from "react";
import ItemList from "../component/item/ItemList";

const Search = () => {
  const [searchInput, setSearchInput] = useState(""); // 입력값
  const [searchQuery, setSearchQuery] = useState("");
  const [typingTimer, setTypingTimer] = useState(null);
  const [suggestions, setSuggestions] = useState([]);

  const recommendedWords = [
    "티셔츠",
    "셔츠",
    "청바지",
    "반바지",
    "자켓",
    "코트",
    "니트",
    "원피스",
    "블라우스",
    "스커트",
    "가디건",
    "바람막이",
    "후드티",
    "트렌치코트",
  ];

  const handleInputChange = (e) => {
    const value = e.target.value;
    setSearchInput(value);

    // 이전 타이머 제거
    if (typingTimer) {
      clearTimeout(typingTimer);
    }

    // 1초 후 추천어 갱신
    const timer = setTimeout(() => {
      if (value.trim() === "") {
        setSuggestions([]);
      } else {
        const filtered = recommendedWords
          .filter((word) => word.toLowerCase().includes(value.toLowerCase()))
          .slice(0, 10);
        setSuggestions(filtered);
      }
    }, 1000);

    setTypingTimer(timer);
  };

  const handleSuggestionClick = (word) => {
    setSearchInput(word);
    setSuggestions([]);
  };

  const handleSearch = () => {
    setSearchQuery(searchInput.trim());
  };

  const handleKeyDown = (e) => {
    if (e.key === "Enter") {
      handleSearch();
    }
  };

  return (
    <div className="search-page">
      <div className={styles.container}>
        <div className={styles.top_container}>
          <div className={styles.searchBox}>
            <input
              type="text"
              placeholder="상품명을 입력하세요"
              className={styles.searchInput}
              value={searchInput}
              onChange={handleInputChange}
              onKeyDown={handleKeyDown}
            />
            <button className={styles.searchButton} onClick={handleSearch}>
              검색
            </button>

            {suggestions.length > 0 && (
              <ul className={styles.suggestionList}>
                {suggestions.map((word, index) => (
                  <li key={index} onClick={() => handleSuggestionClick(word)}>
                    {word}
                  </li>
                ))}
              </ul>
            )}
          </div>
        </div>
        <div className={styles.searchList}>
          <ItemList search={searchQuery} />
        </div>
      </div>
    </div>
  );
};

export default Search;
