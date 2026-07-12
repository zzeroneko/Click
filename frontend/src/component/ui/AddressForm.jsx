import { useState, useEffect } from "react";

const useAddressForm = (address) => {
  const [form, setForm] = useState({
    name: "",
    addressNo: "",
    baseAddress: "",
    detail: "",
  });

  useEffect(() => {
    if (!address || Object.keys(address).length === 0) return;
    setForm({
      name: address.name ?? "",
      addressNo: address.addressNo ?? "",
      baseAddress: address.baseAddress ?? "",
      detail: address.detail ?? "",
    });
  }, [address]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: value }));
  };

  const getTrimmedForm = () => {
    return Object.fromEntries(
      Object.entries(form).map(([key, value]) => [key, value.trim()])
    );
  };

  return {
    form,
    setForm,
    handleChange,
    getTrimmedForm,
  };
};

export default useAddressForm;
