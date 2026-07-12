import { useState } from "react";
import styles from "../assets/style-sheet/WishList.module.css";
import { BsXLg } from "react-icons/bs";
import useNav from "../hook/useNav";

const WishList= ()=> {
  const { go } = useNav();

  // user id로 위시리스트 가져오기
  const [wishlist, setWishlist]= useState([
    {w_no: "000", m_id: "test", i_id: "0", created: "2025-06-20", img_url: "/item-image/women-outer.png"},
    {w_no: "001", m_id: "test", i_id: "9", created: "2025-06-21", img_url: "/item-image/women-outer.png"},
    {w_no: "002", m_id: "test", i_id: "2", created: "2025-06-21", img_url: "/item-image/women-outer.png"},
    {w_no: "003", m_id: "test", i_id: "11", created: "2025-06-25", img_url: "/item-image/women-outer.png"},
    {w_no: "004", m_id: "test", i_id: "7", created: "2025-06-01", img_url: "/item-image/women-outer.png"},
    {w_no: "005", m_id: "test", i_id: "7", created: "2025-07-01", img_url: "/item-image/women-outer.png"},
    {w_no: "006", m_id: "test", i_id: "7", created: "2025-07-01", img_url: "/item-image/women-outer.png"},
  ]);

  // item id를 이용해 아이템 리스트 가져오기
  const item= [
    { id: "0", name: "티셔츠", category: "tops", gender: "women", date: "2025-06-13", price: "19,900", view: "0" },
    { id: "9", name: "바지", category: "bottoms", gender: "women", date: "2025-06-13", price: "50,000", view: "0" },
    { id: "2", name: "치마", category: "bottoms", gender: "women", date: "2025-06-13", price: "40,000", view: "0" },
    { id: "11", name: "블라우스", category: "tops", gender: "women", date: "2025-06-13", price: "29,900", view: "0" },
    { id: "7", name: "자켓", category: "outers", gender: "women", date: "2025-06-13", price: "39,900", view: "0" },
  ];

  const getItemInfo= (i_id)=> item.find(i => i.id === i_id);

  const [filterCategory, setFilterCategory]= useState("all");
  const categories= ["all", "tops", "bottoms", "outers", "etc"];

  const handleDelete= (w_no)=> {
    setWishlist((prev)=> prev.filter(w => w.w_no !== w_no));
  };

  // 최신순 정렬 + 카테고리 필터 적용
  const filteredWishlist= wishlist.filter(w => {
      if (filterCategory === "all") return true;
      const info= getItemInfo(w.i_id);
      return info?.category === filterCategory;
    })
    .sort((a, b)=> new Date(b.created) - new Date(a.created));

  // 월별로 그룹화
  const groupedByMonth = filteredWishlist.reduce((acc, w) => {
    const date = new Date(w.created);
    const key = `${date.getFullYear()}년 ${date.getMonth() + 1}월`;

    if (!acc[key]) acc[key] = [];
    acc[key].push(w);
    return acc;
  }, {});

  return (
    <div className={styles.wishListContainer}>
      <h2 className={styles.wishListTitle}>WISHLIST 위시리스트</h2>

      {/* 카테고리 필터 버튼 */}
      <div className={styles.filterBar}>
        {categories.map(cat => (
          <button
            key={cat}
            className={`${styles.filterBtn} ${filterCategory === cat ? styles.activeFilter : ""}`}
            onClick={() => setFilterCategory(cat)}
          >
            {cat === "all" ? "전체보기" : cat}
          </button>
        ))}
      </div>

      {filteredWishlist.length === 0 ? (
        <div className={styles.emptyMessage}>선택한 카테고리에 해당하는 아이템이 없어요</div>
      ) : (
        <div>
          {Object.entries(groupedByMonth).map(([monthLabel, items]) => (
            <div key={monthLabel} className={styles.monthSection}>
              <div className={styles.monthDivider}>{monthLabel}</div>

              <div className={styles.wishListGrid}>
                {items.map(w => {
                  const info = getItemInfo(w.i_id);
                  if (!info) return null;

                  return (
                    <div key={w.w_no} className={styles.wishItem} onClick={() => go(`/item/${w.i_id}#top`)}>
                      <img src={w.img_url} alt={info.name} className={styles.wishImage} />
                      <div className={styles.wishInfo}>
                        <h3 className={styles.itemName}>{info.name}</h3>
                        <p className={styles.itemPrice}>{info.price}원</p>
                      </div>
                      <button className={styles.deleteBtn} onClick={(e) => {
                        e.stopPropagation();
                        handleDelete(w.w_no);
                      }}>
                        <BsXLg />
                      </button>
                    </div>
                  );
                })}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default WishList;