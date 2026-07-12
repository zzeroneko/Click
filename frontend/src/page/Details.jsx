import { useParams } from "react-router-dom";
import "../assets/style-sheet/Details.css";
import { BsXLg, BsShare } from "react-icons/bs";
import { useEffect, useState } from "react";
import FileList from "../component/item/FileList";
import ReviewList from "../component/item/ReviewList";
import ScrollToHashElement from "../component/ui/ScrollToHashElement";
import ScrollToTopButton from "../component/ui/ScrollToTopButton";
import axios from "axios";
import QnAForm from "./QnAForm";
import useNav from "../hook/useNav";
import { useCart } from "../hook/useContexts";

// 백엔드에서 내려주는 이미지 경로(/uploads/...)를 그대로 사용 (dev에서는 Vite proxy가 백엔드로 전달)
function getImageUrl(url) {
  if (!url) return '';
  if (url.startsWith('http')) return url;
  return url.startsWith('/') ? url : '/' + url;
}

const Details= ()=> {
  const id= useParams().id;
  const [item, setItem] = useState(null);
  const [mainImages, setMainImages] = useState([]);
  const [files, setFiles] = useState([]);
  const [details, setDetails] = useState([]);
  const [color, setColor] = useState([]);
  const [size, setSize] = useState([]);
  const [loved, setLoved] = useState(false);
  const [selectedOption, setSelectedOption] = useState("");
  const [selectedOption2, setSelectedOption2] = useState("");
  const [selected, setSelected] = useState([]);
  const [sum, setSum] = useState();
  const [activeIndex, setActiveIndex] = useState(0);
  const [mainIndex, setMainIndex] = useState(0);
  const { go } = useNav();
  const { addToCart } = useCart();
  const categories = ['상품 정보', '리뷰', 'QnA'];

  // Fetch item details from backend
  useEffect(() => {
    axios.get(`/api/items/${id}`)
      .then(res => {
        setItem(res.data);
        // 이미지 파일 리스트 생성
        const mainImgs = (res.data.mainImageUrls || []).map((url, idx) => ({
          f_no: `main${idx}`,
          i_id: res.data.id,
          main: "1",
          name: getImageUrl(url)
        }));
        const detailImgs = (res.data.detailImageUrls || []).map((url, idx) => ({
          f_no: `detail${idx}`,
          i_id: res.data.id,
          main: "0",
          name: getImageUrl(url)
        }));
        setMainImages(mainImgs);   
        setFiles(detailImgs);      
        setDetails(res.data.productOptions || []);
      })
      .catch(() => {
        alert("상품 정보를 불러오지 못했습니다.");
      });
  }, [id]);

  const mainImgsLimited = mainImages.slice(0, 5);
  const mainImage = mainImgsLimited[mainIndex] || mainImgsLimited[0];

  //item color, size 중복없이 추출
  useEffect(()=> {
    let colors= [];
    let sizes= [];

    details.forEach((descrip)=> {
      const color= descrip.colorName || descrip.color;
      const size= descrip.sizeName || descrip.size;
      if (color && !colors.includes(color)) {
        colors.push(color);
      }
      if (size && !sizes.includes(size)) {
        sizes.push(size);
      }
    });

    setColor(colors);
    setSize(sizes);
  },[details]);

  // item option 선택 후 select list에 추가
  useEffect(() => {
    if (selectedOption && selectedOption2) {
      const detailMatch = details.find(
        (d) => (d.colorName || d.color) === selectedOption && (d.sizeName || d.size) === selectedOption2
      );
      if (!detailMatch) return;
      const itemObj = {
        i_id: id,
        d_no: detailMatch.d_no || `${selectedOption}-${selectedOption2}`,
        color: detailMatch.colorName || detailMatch.color,
        size: detailMatch.sizeName || detailMatch.size,
        price: item ? Math.round(item.price * (100 - (item.discount || 0)) / 100) : 0,
        amount: 1 // 숫자로 저장
      };
      setSelected((prev) =>
        prev.some((option) => option.d_no === itemObj.d_no)
          ? prev
          : [...prev, itemObj]
      );
    }
  }, [selectedOption, selectedOption2, details, id, item]);

  //상품 금액 합계 계산하기
  useEffect(()=> {
    let price= 0;
    
    selected.forEach((item)=> {
      price+= Number(item.price) * Number(item.amount);
    });

    setSum(price.toLocaleString());
  }, [selected]);

  //item 갯수 +1 함수
  function increase(num, thisItem){
    const option = details.find(
      (d) => (d.colorName || d.color) === thisItem.color && (d.sizeName || d.size) === thisItem.size
    );
    const stock = option?.stock ?? 10;

    const countBox= document.querySelectorAll(`.count${num}`);
    const priceBox= document.querySelectorAll(`.price${num}`);

    if(thisItem?.amount < stock){
      const add= Number(thisItem.amount)+1;
      const list= selected.map((i)=> {
        if(i.d_no== thisItem.d_no){
          return {...i, amount: add};
        }else{
          return {...i};
        }
      });
      setSelected(list);
      countBox.forEach((count)=> {count.value= add;});
      priceBox.forEach((price)=> {price.innerHTML= (Number(itemPrice.replace(/,/g, '')) * Number(add)).toLocaleString();});
    }
  }

  //item 갯수 -1 함수
  function decrease(num, thisItem){
    const countBox= document.querySelectorAll(`.count${num}`);
    const priceBox= document.querySelectorAll(`.price${num}`);

    if(thisItem?.amount> 1){
      const minus= Number(thisItem.amount)-1;
      const list= selected.map((i)=> {
        if(i.d_no== thisItem.d_no){
          return {...i, amount: minus};
        }else{
          return {...i};
        }
      });
      setSelected(list);
      countBox.forEach((count)=> {count.value= minus;});
      priceBox.forEach((price)=> {price.innerHTML= (Number(itemPrice.replace(/,/g, '')) * Number(minus)).toLocaleString();});
    }
  }

  //select list에서 item 삭제 함수
  const itemDelete= (targetItem)=> {
    const filter= selected.filter(
      (item)=> !(item.d_no== targetItem.d_no)
    );
    setSelected(filter);
  };

  const buildSelectedItems = () =>
    selected.map((selection) => {
      const option = details.find(
        (detail) =>
          (detail.colorName || detail.color) === selection.color &&
          (detail.sizeName || detail.size) === selection.size
      );
      return {
        itemId: item.id,
        itemName: item.name,
        colorId: option?.colorId,
        colorName: selection.color,
        sizeId: option?.sizeId,
        sizeName: selection.size,
        quantity: selection.amount,
        price: Number(selection.price),
        mainImageUrl: getImageUrl(item.mainImageUrls?.[0] || ""),
      };
    });

  const handleBuyNow = () => {
    if (selected.length === 0) {
      alert("옵션을 선택하세요!");
      return;
    }
    go("/order", { state: { orderItems: buildSelectedItems() } });
  };

  const handleAddToCart = () => {
    if (selected.length === 0) {
      alert("옵션을 선택하세요!");
      return;
    }
    addToCart(buildSelectedItems());
    go("/mypage/cart");
  };

  if (!item) return <div>로딩중...</div>;

  const itemPrice = (item.price * (100 - (item.discount || 0)) / 100).toLocaleString();

  return (
    <div className="details-container">
      <ScrollToTopButton />
      <ScrollToHashElement/>
      <div id="top" className="headerbackground"></div>
      <div className="details-flexbox">
        <div className="details-main">
          {/* 썸네일 리스트 */}
          {mainImgsLimited.length > 1 && (
            <div className="main-thumbnails" style={{ display: 'flex', gap: 8, marginBottom: 12 }}>
              <button
                onClick={() => setMainIndex(i => Math.max(0, i - 1))}
                disabled={mainIndex === 0}
                style={{ marginRight: 8 }}
              >
                &#60;
              </button>
              {mainImgsLimited.map((img, idx) => (
                <img
                  key={img.f_no}
                  src={img.name}
                  alt={`main-thumb-${idx}`}
                  className={mainIndex === idx ? "active" : ""}
                  onClick={() => setMainIndex(idx)}
                  style={{ width: 50, height: 50, objectFit: 'cover', borderRadius: 6, border: mainIndex === idx ? "2px solid #1976d2" : "1px solid #ccc", cursor: "pointer", boxSizing: 'border-box' }}
                />
              ))}
              <button
                onClick={() => setMainIndex(i => Math.min(mainImgsLimited.length - 1, i + 1))}
                disabled={mainIndex === mainImgsLimited.length - 1}
                style={{ marginLeft: 8 }}
              >
                &#62;
              </button>
            </div>
          )}
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', marginBottom: 16 }}>
            <button
              onClick={() => setMainIndex(i => Math.max(0, i - 1))}
              disabled={mainIndex === 0}
              style={{ fontSize: 32, background: 'none', border: 'none', cursor: mainIndex === 0 ? 'not-allowed' : 'pointer' }}
            >
              &#60;
            </button>
            <div className="mainImage" style={{ backgroundImage: `url('${mainImage?.name}')`, margin: '0 16px' }}></div>
            <button
              onClick={() => setMainIndex(i => Math.min(mainImgsLimited.length - 1, i + 1))}
              disabled={mainIndex === mainImgsLimited.length - 1}
              style={{ fontSize: 32, background: 'none', border: 'none', cursor: mainIndex === mainImgsLimited.length - 1 ? 'not-allowed' : 'pointer' }}
            >
              &#62;
            </button>
          </div>

          <div className="details-info">
            <div className="content">
              <div className="details-content1">
                <div className="details-title">
                  <h2>{item.name}</h2>
                  <svg xmlns="http://www.w3.org/2000/svg"
                  fill="currentColor" viewBox="0 0 16 16"
                  onClick={()=> {if(loved){setLoved(false);}else{setLoved(true);}}}>
                    {loved? (<path fillRule="evenodd" d="M8 1.314C12.438-3.248 23.534 4.735 8 15-7.534 4.736 3.562-3.248 8 1.314"/>)
                    :(<path d="m8 2.748-.717-.737C5.6.281 2.514.878 1.4 3.053c-.523 1.023-.641 2.5.314 4.385.92 1.815 2.834 3.989 6.286 6.357 3.452-2.368 5.365-4.542 6.286-6.357.955-1.886.838-3.362.314-4.385C13.486.878 10.4.28 8.717 2.01zM8 15C-7.333 4.868 3.279-3.04 7.824 1.143q.09.083.176.171a3 3 0 0 1 .176-.17C12.72-3.042 23.333 4.867 8 15"/>)}
                  </svg>
                </div>
                <p>{item.discount && (<s>{item.price}원</s>)}</p>
                <p className="price">{item.discount? (<>{item.discount}% <b>{itemPrice}원</b></>):(<b>{itemPrice}원</b>)} </p>
                <div className="details-descript">
                  <div>
                    {color.length} {color.length === 1 ? "color" : "colors"} - {color.map((c, index) => (
                      <span key={index}>{c} </span>
                    ))}
                  </div>
                  <div>
                    {size.length} {size.length === 1 ? "size" : "sizes"} - {size.map((s, index) => (
                      <span key={index}>{s} </span>
                    ))}
                  </div>
                  <pre>{item.description}</pre>
                  <p>배송비 3,000원 (70,000원 이상 구매 시 무료)</p>
                </div>
                <div className="details-optionBox">
                  <div className="options">
                    <span className="option-title">color</span>
                    <select value={selectedOption} onChange={(e) => { setSelectedOption(e.target.value); setSelectedOption2(""); }}>
                      <option disabled value="">--옵션 선택--</option>
                      {color.map((item, index) => <option key={index} value={item}>{item}</option>)}
                    </select>
                  </div>
                  <div className="options">
                    <span className="option-title">size</span>
                    <select value={selectedOption2} disabled={!selectedOption} onChange={(e) => setSelectedOption2(e.target.value)}>
                      <option disabled value="">--옵션 선택--</option>
                      {size.map((item, index) => {
                        // 현재 선택된 color와 이 size 조합의 stock을 찾음
                        const option = details.find(
                          (d) => (d.colorName || d.color) === selectedOption && (d.sizeName || d.size) === item
                        );
                        const stock = option?.stock ?? 0;
                        return (
                          <option key={index} value={item} disabled={stock === 0}>
                            {item} {stock === 0 ? '(품절)' : ''}
                          </option>
                        );
                      })}
                    </select>
                  </div>
                </div>
                {selected?.map((item, index) => (
                  <div key={item.d_no} className="choiceItemBox">
                    color: {item.color}, size: {item.size}
                    <div className="countItemBox">
                      <div className="flexbox">
                        <div className="flexbox">
                          <button onClick={() => { decrease(index, item) }}>-</button>
                          <input
                            className={'details-count count' + index}
                            value={item.amount}
                            readOnly
                          />
                          <button onClick={() => { increase(index, item) }}>+</button>
                        </div>
                        <div className={"details-price price" + index}>
                          {Number(item.price).toLocaleString()}
                        </div>
                      </div>
                      <BsXLg onClick={() => { itemDelete(item); setSelectedOption(""); setSelectedOption2(""); }} />
                    </div>
                  </div>
                ))}

                {selected.length > 0 && <div className="details-sum">총 상품 금액 : {sum} 원</div>}

              </div>
              <div className="details-btngroup">
                <button
                  onClick={handleBuyNow}
                >
                  구매하기
                </button>
                <button
                  onClick={handleAddToCart}
                >
                  장바구니
                </button>
                <BsShare />
              </div>
            </div>
          </div>

          <div className="details-sub">
            <div className="details-categoryBox">
              {categories.map((name, index)=> (
                <div
                  key={index}
                  className={index== activeIndex? 'view': ''}
                  onClick={()=> {setActiveIndex(index); go(`/item/${id}#sub-box`);}}
                >
                  {name}
                </div>
              ))}
            </div>

            <div id="sub-box" className="sub-content">
              <div className="information" style={{ display: activeIndex== 0? 'flex': 'none' }}>
                <FileList files={files}/>
              </div>
              <div className="review" style={{ display: activeIndex== 1? 'block': 'none' }}>
                <ReviewList itemId={id}/>
              </div>
              <div className="QnA" style={{ display: activeIndex== 2? 'block': 'none' }}>
                <QnAForm itemId={id} userId={item?.userId || 1} />
              </div>
            </div>
            
          </div>
        </div>

        <div className="details-content">
          <div className="details-content1">
            <div className="details-title">
              <h2>{item.name}</h2>
              <svg xmlns="http://www.w3.org/2000/svg"
                fill="currentColor" viewBox="0 0 16 16"
                onClick={() => { if (loved) { setLoved(false); } else { setLoved(true); } }}>
                {loved ? (<path fillRule="evenodd" d="M8 1.314C12.438-3.248 23.534 4.735 8 15-7.534 4.736 3.562-3.248 8 1.314" />)
                  : (<path d="m8 2.748-.717-.737C5.6.281 2.514.878 1.4 3.053c-.523 1.023-.641 2.5.314 4.385.92 1.815 2.834 3.989 6.286 6.357 3.452-2.368 5.365-4.542 6.286-6.357.955-1.886.838-3.362.314-4.385C13.486.878 10.4.28 8.717 2.01zM8 15C-7.333 4.868 3.279-3.04 7.824 1.143q.09.083.176.171a3 3 0 0 1 .176-.17C12.72-3.042 23.333 4.867 8 15" />)}
              </svg>
            </div>
            
            <p>{item.discount && (<s>{item.price}원</s>)}</p>
            <p className="price">{item.discount? (<>{item.discount}% <b>{itemPrice}원</b></>):(<b>{itemPrice}원</b>)} </p>
            <div className="details-descript">
              <div>
                {color.length} {color.length === 1 ? "color" : "colors"} - {color.map((c, index) => (
                  <span key={index}>{c} </span>
                ))}
              </div>
              <div>
                {size.length} {size.length === 1 ? "size" : "sizes"} - {size.map((s, index) => (
                  <span key={index}>{s} </span>
                ))}
              </div>
              <pre>{item.description}</pre>
              <p>배송비 3,000원 (70,000원 이상 구매 시 무료)</p>
            </div>
            
            <div className="details-optionBox">
              <div className="options">
                <span className="option-title">color</span>
                <select value={selectedOption} onChange={(e) => { setSelectedOption(e.target.value); setSelectedOption2(""); }}>
                  <option disabled value="">--옵션 선택--</option>
                  {color.map((item, index) => <option key={index} value={item}>{item}</option>)}
                </select>
              </div>
              <div className="options">
                <span className="option-title">size</span>
                <select value={selectedOption2} disabled={!selectedOption} onChange={(e) => setSelectedOption2(e.target.value)}>
                  <option disabled value="">--옵션 선택--</option>
                  {size.map((item, index) => {
                    // 현재 선택된 color와 이 size 조합의 stock을 찾음
                    const option = details.find(
                      (d) => (d.colorName || d.color) === selectedOption && (d.sizeName || d.size) === item
                    );
                    const stock = option?.stock ?? 0;
                    return (
                      <option key={index} value={item} disabled={stock === 0}>
                        {item} {stock === 0 ? '(품절)' : ''}
                      </option>
                    );
                  })}
                </select>
              </div>
            </div>
            {selected?.map((itemObj, index) => (
              <div key={itemObj.d_no} className="choiceItemBox">
                color: {itemObj.color}, size: {itemObj.size}
                <div className="countItemBox">
                  <div className="flexbox gap10">
                    <div className="flexbox">
                      <button onClick={() => { decrease(index, itemObj) }}>-</button>
                      <input
                        className={'details-count count' + index}
                        value={itemObj.amount}
                        readOnly
                      />
                      <button onClick={() => { increase(index, itemObj) }}>+</button>
                    </div>
                    <div className={"details-price price" + index}>
                      {Number(itemObj.price).toLocaleString()}
                    </div>
                  </div>
                  <BsXLg onClick={() => { itemDelete(itemObj); setSelectedOption(""); setSelectedOption2(""); }} />
                </div>
              </div>
            ))}
            {selected.length > 0 && <div className="details-sum">총 상품 금액 : {sum} 원</div>}
          </div>

          <div className="details-btngroup">
            <button
              onClick={handleBuyNow}
            >
              구매하기
            </button>
            <button
              onClick={handleAddToCart}
            >
              장바구니
            </button>
            <BsShare />
          </div>
        </div>
      </div>  
    </div>
  );
};

export default Details;