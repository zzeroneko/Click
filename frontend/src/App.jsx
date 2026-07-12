import { Route, Routes, useLocation } from "react-router-dom";

import Header from "./component/ui/Header";
import Footer from "./component/ui/Footer";
import Main from "./page/Main";
import Login from "./page/Login";
import SignUp from "./page/SignUp";
import Category from "./page/Category";
import Details from "./page/Details";
import Setting from "./page/Setting";
import Search from "./page/Search";
import Providers from "./Providers";
import MyPage from "./page/MyPage";
import EditProfile from "./page/EditProfile";
import Review from "./page/Review";
import Cart from "./page/Cart";
import WishList from "./page/WishList";
import MyPageNav from "./component/ui/MyPageNav";
import Order from "./page/Order";
import OrderList from "./page/OrderList";
import OrderDetail from "./page/OrderDetail";

const shouldHideLayout = (pathname) => {
  // 경로를 소문자로 변환하여 대소문자 구분 없이 비교
  const path = pathname.toLowerCase();

  // 레이아웃을 숨겨야 하는 경로 패턴
  const noLayoutPatterns = [
    /^\/login$/,
    /^\/signup$/,
    /^\/editprofile$/,
    /^\/mypage(\/.*)?$/, // /mypage와 그 하위 경로 모두 포함
    /^\/review\/\d+$/, // /review/숫자
  ];

  return noLayoutPatterns.some((regex) => regex.test(path));
};

function App() {
  const location = useLocation();
  const hideLayout = shouldHideLayout(location.pathname);

  return (
    <Providers>
      {!hideLayout && <Header />}
      <Routes>
        <Route path="/" element={<Main />} />
        <Route path="/login" element={<Login />} />
        <Route path="/signup" element={<SignUp />} />
        <Route path="/category/:category" element={<Category />} />
        <Route path="/category/:category/:subCategory" element={<Category />} />
        <Route path="/item/:id" element={<Details />} />
        <Route path="/order" element={<Order />} />
        <Route path="/search" element={<Search />} />
        <Route path="/editprofile" element={<EditProfile />} />
        <Route path="/review/:id" element={<Review />} />
        <Route path="/mypage" element={<MyPageNav />}>
          <Route path="profile" element={<MyPage />} />
          <Route path="setting" element={<Setting />} />
          <Route path="cart" element={<Cart />} />
          <Route path="wishlist" element={<WishList />} />
          <Route path="orders" element={<OrderList />} />
          <Route path="orders/:id" element={<OrderDetail />} />
        </Route>
      </Routes>
      {!hideLayout && <Footer />}
    </Providers>
  );
}

export default App;
