import { useMemo } from "react";
import DatePicker from "react-datepicker";
import { ko } from "date-fns/locale";
import "react-datepicker/dist/react-datepicker.css";
import "../../assets/style-sheet/DatePicker.css";

const parseToDate = (val) => {
  if (!val) return null;
  if (val instanceof Date) return val;
  if (typeof val === "string") {
    const normalized = val
      .replace("년", "-")
      .replace("월", "-")
      .replace("일", "")
      .trim();
    const date = new Date(normalized);
    return isNaN(date) ? null : date;
  }
  return null;
};

const DateInput = ({ value, onChange, name, ...props }) => {
  const selectedDate = useMemo(() => parseToDate(value), [value]);

  const handleChange = (date) => {
    if (!date) return;

    const isoString = date.toISOString().split("T")[0];
    onChange?.({ target: { name, value: isoString } });
  };

  return (
    <DatePicker
      locale={ko}
      selected={selectedDate}
      onChange={handleChange}
      dateFormat="yyyy년 MM월 dd일"
      placeholderText="날짜 선택"
      showMonthDropdown
      showYearDropdown
      dropdownMode="select"
      {...props}
    />
  );
};

export default DateInput;
