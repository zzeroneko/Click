import { useEffect, useMemo, useState } from "react";
import "../../assets/style-sheet/ReviewList.css";
import { TbStar, TbStarFilled, TbStarHalfFilled } from "react-icons/tb";
import SelectButtonGroup from "../ui/SelectButtonGroup";
import useNav from "../../hook/useNav";

const ReviewList= (props)=> {
    const id= props.itemId
    const [average, setAverage]= useState(0);
    const [scoreCounts, setScoreCounts] = useState({});
    const { go }= useNav();
    const [sortType, setSortType] = useState("최신순");

    const maxCount= Math.max(...Object.values(scoreCounts));

    const review = useMemo(() => [
        {r_id: "000", m_id: "user01", i_id: id, content: "생각보다 사이즈가 큽니다! 저는 오버핏을 좋아해서 넘무 마음에 들어요 ㅎㅎ", score: 3, date: new Date()},
        {r_id: "001", m_id: "user02", i_id: id, content: "예쁨", score: 4.5, date: new Date().toISOString()},
        {r_id: "002", m_id: "user03", i_id: id, content: "고민했던 시간이 아까운 것 같아요. 당장 사세요. 실물 >= 사진", score: 5, date: new Date()},
        {r_id: "003", m_id: "user04", i_id: id, content: "흠 가격 값은 못하는 듯", score: 3, date: new Date().toISOString()},
        {r_id: "004", m_id: "user05", i_id: id, content: "하트하트~~ *_*", score: 3, date: new Date().toISOString()},
        {r_id: "005", m_id: "user06", i_id: id, content: "good", score: 4, date: new Date().toISOString()},
    ], [id]);
    
    useEffect(()=> {
        let total= 0;
        const counts= { 5: 0, 4: 0, 3: 0, 2: 0, 1: 0 };

        review.forEach((r)=> {
            total+= r.score;
            const rounded = Math.floor(r.score); 
            counts[rounded] = (counts[rounded] || 0) + 1;
        });

        setAverage(Math.round((total / review.length) * 100) / 100);
        setScoreCounts(counts);
    }, [review]);

    const renderStars = (score) => {
        const stars = [];
        const rounded = Math.round(score * 2) / 2; // 0.5 단위 반올림

        for (let i = 1; i <= 5; i++) {
            if (i <= rounded) {
            stars.push(<TbStarFilled key={i} className="star filled" />);
            } else if (i - 0.5 === rounded) {
            stars.push(<TbStarHalfFilled key={i} className="star half" />);
            } else {
            stars.push(<TbStar key={i} className="star empty" />);
            }
        }

        return stars;
    };

    return (
        <div className="review-container">
            <div className="review-summary">
                <div className="review-title">REVIEW ({review.length})</div>

                <div className="review-averageBox">

                    <div className="review-average">
                        <div>
                            <TbStarFilled />&nbsp;{average}
                        </div>
                        <button onClick={()=> {go(`/review/${id}`)}}>리뷰 작성</button>
                    </div>

                    <div className="review-count">
                    {Object.keys(scoreCounts)
                        .sort((a, b) => b - a)
                        .map((score) => (
                        <div key={score} className="review-barRow">
                            <div className="review-scoreLabel">{score}점</div>
                            <div className="review-barBackground">
                            <div
                                className="review-barFill"
                                style={{
                                width: `${(scoreCounts[score] / maxCount) * 100}%`,
                                }}
                            ></div>
                            </div>
                            <div className="review-scoreCount">{scoreCounts[score]}</div>
                        </div>
                        ))} 
                    </div>
                    
                </div>

                <div className="review-sort">
                    <SelectButtonGroup
                        options={["최신순", "별점순"]}
                        selected={sortType}
                        onChange={(value) => {
                        console.log("선택된 정렬:", value);
                        setSortType(value);
                        }}
                    />
                </div>
            </div>

            <div className="review-list">
                {review.map((r) => (
                <div key={r.r_id} className="review-item">
                    <div className="review-idScore">
                        <span className="review-stars">{renderStars(r.score)}({r.score}점)</span>
                        <span>{r.m_id}</span>
                    </div>
                    <div className="review-content">
                        {r.content}
                    </div>
                </div>
                ))}
            </div>
        </div>
    );
}

export default ReviewList;