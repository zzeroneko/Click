import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import "../assets/style-sheet/Category.css";
import womenouter from "../assets/category-image/women-outer.png";
import womentop from "../assets/category-image/women-top.png";
import womenbottom from "../assets/category-image/women-bottom.png";
import womenetc from "../assets/category-image/women-etc.png";
import menouter from "../assets/category-image/men-outer.png";
import mentop from "../assets/category-image/men-top.png";
import menbottom from "../assets/category-image/men-bottom.png";
import menetc from "../assets/category-image/men-etc.png";
import ItemList from "../component/item/ItemList";
import { TbSquareRoundedArrowDown, TbSquareRoundedArrowUp } from "react-icons/tb";
import ScrollToHashElement from "../component/ui/ScrollToHashElement";
import ScrollToTopButton from "../component/ui/ScrollToTopButton";
import { BsChevronDown } from "react-icons/bs";
import useNav from "../hook/useNav";

const Category = () => {
  const category = useParams().category;
  const subCategory = useParams().subCategory;
  const [showFilter, setShowFilter] = useState(false);
  const [page, setPage] = useState(0);
  const [sortType, setSortType] = useState("most loved");
  const options= ["most loved", "most recently", "star rating", "price"];
  const { go } = useNav();

  const categoryList = [
    { name: "outers", url: `${category}outer` },
    { name: "tops", url: `${category}top` },
    { name: "bottoms", url: `${category}bottom` },
    { name: "etc", url: `${category}etc` },
  ];

  if (category == "women") {
    categoryList[0].url = womenouter;
    categoryList[1].url = womentop;
    categoryList[2].url = womenbottom;
    categoryList[3].url = womenetc;
  } else if (category == "men") {
    categoryList[0].url = menouter;
    categoryList[1].url = mentop;
    categoryList[2].url = menbottom;
    categoryList[3].url = menetc;
  }

  useEffect(() => {
    if (subCategory) {
      const others = document.querySelectorAll(
        `.category-item:not(.${subCategory})`
      );
      const focus = document.querySelector(`.${subCategory}`);

      others.forEach((el) => {
        el.style.opacity = "0.7";
      });
      focus.style.opacity = "1";
    } else {
      const all = document.querySelectorAll(`.category-item`);

      all.forEach((el) => {
        el.style.opacity = "1";
      });
    }
  }, [subCategory]);

  const focusImg = (name) => {
    const others = document.querySelectorAll(`.category-item:not(.${name})`);
    const clickItem = document.querySelector(`.${name}`);

    others.forEach((el) => {
      el.style.opacity = "0.7";
    });
    clickItem.style.opacity = "1";

    go(`/category/${category}/${name}#category`);
  };

  // 페이지네이션 UI
  const handlePrevPage = () => setPage((p) => Math.max(0, p - 1));
  const handleNextPage = () => setPage((p) => p + 1);

  // 정렬 옵션 선택 핸들러
  const handleSelect = (option) => {
    setSortType(option);
    setShowFilter(false);
  };

  return (
    <div className="category">
      <ScrollToTopButton/>
      <ScrollToHashElement />
      <div id="top" className="category-container">
        {/* 카테고리 스타일 분리 : new, all page*/}
        {category == "new" || category == "all" ? (
          <div>
            <div className="categoryHeader"></div>
            <div className="categorySubImg">
              <h1 className="categoryTitle">
                {category == "new" ? "New Arrivals" : "All Products"}
              </h1>
              <p className="categorySubTitle">
                {category == "new"
                  ? "최신 상품을 만나보세요!"
                  : "모든 상품을 확인해보세요!"}
              </p>
            </div>
          </div>
        ) : (
          // women, men page
          <div>
            <div
              className="categoryImg"
              style={{
                backgroundImage: `url('/category-image/category-${category}.png')`,
              }}
            >
              <h1 className="categoryTitle">
                {category.charAt(0).toUpperCase() + category.slice(1)} Collection
              </h1>
              <p>Summer Season 2025.06.05- 2025.07.17</p>
              <p>15% ~ 60% sale</p>
            </div>

            <div id="category" className="category-content">
              {categoryList.map((item) => (
                <div
                  key={item.name}
                  className={"category-item " + item.name}
                  onClick={() => focusImg(item.name)}
                >
                  <p>{item.name}</p>
                  <img src={item.url} alt={`${item.name} Image`} />
                </div>
              ))}
            </div>
            
          </div>
        )}
      </div>
      
      <div className="category-all-MostLoved">
        <div className="category-choice">
          <div className="sort-title" onClick={() => setShowFilter((prev) => !prev)}>
            <h2>{sortType}</h2>
            <span
              className={showFilter ? "down" : "up"}
            >
              <BsChevronDown />
            </span>
          </div>
          {(sortType== "star rating" || sortType== "price") && !showFilter && (
            <div className="sort-icons">
              {sortType== "price"? (<TbSquareRoundedArrowUp />):(<TbSquareRoundedArrowDown />)}
              {sortType== "price"? (<TbSquareRoundedArrowDown />):(<TbSquareRoundedArrowUp />)}
            </div>
          )}

          {showFilter && (
            <div className="filter-options">
              {options.map((option) => {
                if (option === sortType) return null;
                return (
                <h3 key={option} onClick={() => handleSelect(option)}>
                  {option}
                </h3>)
              })}
            </div>
          )}

          <div className="filter-container">
            <p className={!subCategory? ("this-category"): (`${subCategory}`)}
              onClick={()=> go("/category/women#category")}>all</p>
            {categoryList.map((item) => (
              <p key={item.name} 
                className={subCategory== item.name ? "this-category": ""}
                onClick={()=> focusImg(item.name)}>{item.name}</p>
            ))}
          </div>

        </div>

        {/* 상품 리스트 */}
        <div className="itemList">
          <ItemList
            category={subCategory || "all"}
            gender={["women", "men"].includes(category) ? category : undefined}
            sortType={sortType}
            page={page}
          />
        </div>
        
        {/* 페이지네이션 */}
        <div style={{ margin: "20px 0" }}>
          <button onClick={handlePrevPage} disabled={page === 0}>이전</button>
          <span style={{ margin: "0 10px" }}>페이지 {page + 1}</span>
          <button onClick={handleNextPage}>다음</button>
        </div>

      </div>
    </div>
  );
};

export default Category;
