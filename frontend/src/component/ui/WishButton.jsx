import { AiFillHeart, AiOutlineHeart } from "react-icons/ai";
import { useWish } from "../../hook/useContexts";

const WishButton = ({ item }) => {
  const { wishItems, addToWish, removeFromWish } = useWish();

  const isWished = wishItems.some((i) => i.id === item.id);

  const toggleWish = (e) => {
    e.stopPropagation();
    if (isWished) {
      removeFromWish(item.id);
    } else {
      addToWish(item);
    }
  };

  return (
    <div onClick={toggleWish} style={{ cursor: "pointer" }}>
      {isWished ? (
        <AiFillHeart size={24} color="red" />
      ) : (
        <AiOutlineHeart size={24} color="gray" />
      )}
    </div>
  );
};
export default WishButton;
