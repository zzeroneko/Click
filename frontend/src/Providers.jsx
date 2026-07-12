import AuthProvider from "./api/AuthProvider";
import CartProvider from "./api/CartProvider";
import LastProvider from "./api/LastProvider";
import WishProvider from "./api/WishProvider";
import AddressProvider from "./api/AddressProvider";

const Providers = ({ children }) => {
  return (
    <AuthProvider>
      <CartProvider>
        <WishProvider>
          <AddressProvider>
            <LastProvider>
              {children}
            </LastProvider>
          </AddressProvider>
        </WishProvider>
      </CartProvider>
    </AuthProvider>
  );
};
export default Providers;
