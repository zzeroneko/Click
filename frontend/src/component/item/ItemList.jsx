// Props:
//   - category: 대분류 (예: 'women', 'men', ...)
//   - gender: 성별 (예: 'female', 'male', ...)
//   - searchText: 검색어
//   - sortType: 정렬 타입
//   - page: 페이지 번호

import { useEffect, useState } from "react";
import axios from "axios";
import "../../assets/style-sheet/ItemList.css";
import useNav from "../../hook/useNav";

const ItemList = ({ category, gender, searchText = "", sortType = "latest", page = 0 }) => {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const { go } = useNav();

  useEffect(() => {
    setLoading(true);
    setError(null);
    
    const params = {
      category,
      gender,
      page,
      size: 12 // 한 페이지당 12개 아이템
    };
    
    if (searchText.trim()) {
      params.search = searchText.trim();
    }
    
    if (sortType) {
      params.sort = sortType;
    }
    
    //console.log("ItemList API 호출 파라미터:", params);
    
    axios.get("/api/items", { params })
      .then(res => {
        console.log("ItemList API 응답:", res.data);
        setItems(res.data);
      })
      .catch((err) => {
        console.error("ItemList API 오류:", err);
        setError("상품 목록을 불러오지 못했습니다.");
      })
      .finally(() => setLoading(false));
  }, [category, gender, sortType, page, searchText]);

  function onItemClick(id){
    go(`/item/${id}#top`);
  }

  // const filteredItems = items.filter((item) =>
  //   item.name.toLowerCase().includes(search.toLowerCase())
  // );

  if (loading) return <div>로딩중...</div>;
  if (error) return <div>{error}</div>;

  return (
    <div className="item-list">
      {(!Array.isArray(items) || items.length === 0) && <div>상품이 없습니다.</div>}
      {(Array.isArray(items) ? items : []).map((item) => {
        const imgUrl = item.mainImageUrls && item.mainImageUrls.length > 0 ? item.mainImageUrls[0] : "";
        return (
          <div
            key={item.id}
            className="item-card"
            onClick={() => onItemClick(item.id)}
          >
            <div className="image-container" style={{
              backgroundImage: imgUrl ? `url('${imgUrl}')` : undefined,
            }}>
              <svg xmlns="http://www.w3.org/2000/svg" width="25" height="25" fill="currentColor" viewBox="0 0 16 16">
                <path d="m8 2.748-.717-.737C5.6.281 2.514.878 1.4 3.053c-.523 1.023-.641 2.5.314 4.385.92 1.815 2.834 3.989 6.286 6.357 3.452-2.368 5.365-4.542 6.286-6.357.955-1.886.838-3.362.314-4.385C13.486.878 10.4.28 8.717 2.01zM8 15C-7.333 4.868 3.279-3.04 7.824 1.143q.09.083.176.171a3 3 0 0 1 .176-.17C12.72-3.042 23.333 4.867 8 15" />
              </svg>
            </div>
            <div className="item-details">
              <p><strong>{item.name}</strong></p>
              <p>{item.price?.toLocaleString()}원</p>
            </div>
          </div>
        );
      })}
    </div>
  );
};

export default ItemList;
