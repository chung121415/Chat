import { useEffect, useState } from "react";
import { useSearchParams, useNavigate } from "react-router-dom";
import axios from "axios";

const PaymentCallback = () => {
  const [searchParams] = useSearchParams();
  const [status, setStatus] = useState("loading"); 
  const navigate = useNavigate();

  useEffect(() => {
    
    const vnp_ResponseCode = searchParams.get("vnp_ResponseCode");

    
    const verifyPayment = async () => {
      try {
        
        if (vnp_ResponseCode === "00") {
          setStatus("success");
          
        } else {
          setStatus("error");
        }
      } catch (error) {
        console.error("Lỗi xác nhận thanh toán:", error);
        setStatus("error");
      }
    };

    verifyPayment();
  }, [searchParams]);

  return (
    <div style={{ textAlign: "center", marginTop: "100px" }}>
      {status === "loading" && <h2>Đang xử lý giao dịch...</h2>}

      {status === "success" && (
        <div>
          <h2 style={{ color: "green" }}>Thanh toán thành công!</h2>
          <p>Cảm ơn bạn đã mua sắm tại Chatt.</p>
          <button onClick={() => navigate("/shop")}>Quay lại cửa hàng</button>
        </div>
      )}

      {status === "error" && (
        <div>
          <h2 style={{ color: "red" }}>Thanh toán thất bại</h2>
          <p>Giao dịch đã bị hủy hoặc có lỗi xảy ra.</p>
          <button onClick={() => navigate("/shop")}>Thử lại</button>
        </div>
      )}
    </div>
  );
};

export default PaymentCallback;
