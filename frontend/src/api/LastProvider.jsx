import { useEffect, useState } from "react";
import { useLocation } from "react-router-dom";
import { LastContext } from "../Contexts";

const LastProvider = ({ children }) => {
  const location = useLocation();
  const [lastLocation, setLastLocation] = useState(null);

  useEffect(() => {
    const ignorePaths = ["/login", "/signup"];
    if (!ignorePaths.includes(location.pathname)) {
      setLastLocation(location);
    }
  }, [location]);

  return (
    <LastContext.Provider value={lastLocation}>
      {children}
    </LastContext.Provider>
  );
};
export default LastProvider;