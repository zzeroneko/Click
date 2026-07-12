import { useContext } from "react";
import { AuthContext, CartContext, WishContext, LastContext, AddressContext } from "../Contexts";

export const useAuth = () => useContext(AuthContext);
export const useCart = () => useContext(CartContext);
export const useWish = () => useContext(WishContext);
export const useLast = () => useContext(LastContext);
export const useAddress = () => useContext(AddressContext);