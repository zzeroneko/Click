import { useCallback } from "react";

const Postcode = (setForm) => {
  const loadPostcodeScript = useCallback(() => {
    const existing = document.getElementById("daum-postcode-script");
    if (existing) return Promise.resolve();

    return new Promise((resolve) => {
      const script = document.createElement("script");
      script.src =
        "//t1.daumcdn.net/mapjsapi/bundle/postcode/prod/postcode.v2.js";
      script.id = "daum-postcode-script";
      script.onload = resolve;
      document.body.appendChild(script);
    });
  }, []);

  const handleAddressSearch = async () => {
    await loadPostcodeScript();
    new window.daum.Postcode({
      oncomplete: ({ zonecode, address }) => {
        setForm((prev) => ({
          ...prev,
          addressNo: zonecode,
          baseAddress: address,
        }));
      },
    }).open();
  };

  return { handleAddressSearch };
};

export default Postcode;
