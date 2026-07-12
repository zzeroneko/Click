import { useState } from "react";
import "../assets/style-sheet/Review.css";
import { useParams } from "react-router-dom";
import { BsXLg } from "react-icons/bs";
import { TbStar, TbStarFilled, TbStarHalfFilled } from "react-icons/tb";
import useNav from "../hook/useNav";

const Review= ()=> {
    const itemId= useParams().id;
    const [rating, setRating] = useState(0);
    const [comment, setComment] = useState("");
    const { go } = useNav();

    //itemId, user id를 이용해서 orderList 받아오기
    const orderItem= {
        o_no: "000", 
        m_id: "test", 
        i_id: itemId, 
        d_no: "000", 
        amount: 1, 
        date: new Date().toISOString(), 
        a_no: "01", 
        result: "1"
    };

    //itemId를 이용해 item 정보 불러오기
    const item= {
        id: itemId, 
        name: "상품 이름", 
        category: "tops", 
        gender: "women", 
        date: "2025-06-13", 
        price: "41,000", 
        view: "0", 
        description: "상품 설명", 
        discount: "15",
    };

    // itemId, main 여부를 이용해 image file 불러오기
    const file= {f_no: "000", i_id: itemId, main: "1", name: "/item-image/women-outer.png"};

    // orderItem에 d_no를 이용해 details 정보 불러오기
    const details= {d_no: "000", i_id: "0", color: "black", size: "M", amount: "5"};

    const handleSubmit = (e) => {
        e.preventDefault();

        const review = {
        rating,
        comment,
        date: new Date().toISOString(),
        };

        console.log("리뷰 제출됨:", review);

        // 초기화
        setRating(0);
        setComment("");
    };

    return (
    <div className="review-form-container">
        <div className="centerSortBox">
            <div className="review-form-header">
                <span className="review-form-logo">CLICK!</span>
                <BsXLg onClick={() => {go(`/item/${itemId}`);}} />
            </div>

            <div className="item-info">
                <img src={file.name} alt={item.name} />
                <div>
                    <h3 className="itemName">{item.name}</h3>
                    <h4>(color: {details.color}, size: {details.size}, 수량: {orderItem.amount})</h4>
                    <h4>{orderItem.date}</h4>
                </div>
            </div>

            <div className="review-form-content">
                <h2>상품에 만족하셨나요?</h2>
                <form onSubmit={handleSubmit} className="review-form">
                    <div className="rating-input">
                    {[1, 2, 3, 4, 5].map((star) => {
                        const icon =
                        rating >= star
                            ? <TbStarFilled />
                            : rating >= star - 0.5
                            ? <TbStarHalfFilled />
                            : <TbStar />;
                        return (
                        <span key={star} onClick={() => {if (rating === star) {
                                                        setRating(star - 0.5); // 이미 꽉 찬 별을 클릭하면 별 반개로 변경
                                                        } else {
                                                        setRating(star);
                                                        }}}>
                            {icon}
                        </span>
                        );
                    })}
                        <span className="score">({rating}점)</span>
                    </div>
                    <h4>(별을 한번 더 클릭하면 반 별이 됩니다)</h4>

                    <textarea
                    className="review-comment-input"
                    placeholder="리뷰 내용을 입력해주세요"
                    value={comment}
                    onChange={(e) => setComment(e.target.value)}
                    required
                    />

                    <div className="review-button-group" onClick={()=> {go(-1);}}>
                        <button className="review-cancel">취소</button>
                        <button className="review-submit" type="submit">제출</button>
                    </div>
                    
                </form>
            </div>
        </div>
    </div>
  );
};

export default Review;