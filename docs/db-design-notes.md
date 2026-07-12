# * 상품관련 table 정리 *

- <items 상품>

   -----------------보여지는 부분-----------------
(name)   상품 이름
(price)   가격 >>> "29,900"처럼 문자열
(sold_out)   품절 여부(0/1) >>> 연결된 details 에서 amount 합이 0일때 true
(view)   조회수 
   ----------------그외 필요한 부분----------------
(gender)   women, men >>> itemList 불러올 때 filter 값
(category)   outers, tops, bottoms, etc >>> itemList 불러올 때 filter 값
(created)   등록일 >>> new page 불러올 때 filter 값
(i_id)   item id(pk) >>> 다른 table과 연결할 때 사용

- <details 상세정보>

   -----------------보여지는 부분-----------------
(color)   상품 색상
(size)   상품 사이즈
(amount)   상품 수량 >>> 품절 여부 결정
   ----------------그외 필요한 부분----------------
(i_id)   item id >>> details 불러올 때 filter 값
(d_no)   상세정보 번호(pk) >>> "000"처럼 문자열 (0은 item id, 00은 detail 번호)
              동일한 상품인지 비교할 때 사용

- <files 이미지>

   -----------------보여지는 부분-----------------
(name)   이미지 저장 경로
   ----------------그외 필요한 부분----------------
(main)   main 이미지 여부(0/1) >>> 다른 table의 img_url로 사용
(i_id)   item id >>> details 불러올 때 filter 값
(f_no)   이미지 번호 >>> sort 순서로 사용
         (main 이미지 경로를 다른 테이블에 같이 저장하면
          pk설정을 안해도 괜찮을 것 같아요)

- <wishlist 관심목록>

   -----------------보여지는 부분-----------------
(i_id)   상품 이름, 가격, 카테고리 >>> items id랑 연결, sort 기준 값
(created)   관심목록 등록일 >>> sort 기준 값
(img_url)   main 이미지
   ----------------그외 필요한 부분----------------
(m_id)   사용자 아이디 >>> wishlist 불러올 때 filter 값
(w_no)   관심목록 번호(pk) >>> wishlist에서 삭제할 때 사용

- <cart 장바구니>

   -----------------보여지는 부분-----------------
(i_id)   상품 이름, 가격 >>> items id랑 연결
(d_no)   상품 색상, 사이즈 >>> details no랑 연결
(amount)   구매 수량
(created)   장바구니 등록일 >>> sort 기준 값
(img_url)   main 이미지
   ----------------그외 필요한 부분----------------
(m_id)   주문자 아이디 >>> cart 불러올 때 filter 값
(c_no)   장바구니 번호(pk) >>> cart에서 삭제할 때 사용

- <orders 주문>

   -----------------보여지는 부분-----------------
(i_id)   상품 이름, 가격 >>> items id랑 연결
(d_no)   상품 색상, 사이즈 >>> details no랑 연결
(amount)   구매 수량
(created)   주문일 >>> 주문내역에서 sort 기준 값
(img_url)   main 이미지
   ----------------그외 필요한 부분----------------
(m_id)   주문자 아이디 >>> orders 불러올 때 filter 값
(a_no)   우편번호 >>> 주소 리스트에서 main 여부 판별해서 받아오기
(o_no)   주문 번호(pk)

- <reviews 리뷰>

   -----------------보여지는 부분-----------------
(m_id)   작성자 아이디
(created)   리뷰 등록일 >>> sort 기준 값
(score)   별점 >>> 0.5~5점(0.5점 기준), sort 기준 값
(content)   리뷰 내용
   ----------------그외 필요한 부분----------------
(i_id)   item id >>> reviewList 불러올 때 filter 값
(r_no)   리뷰 번호(pk)
