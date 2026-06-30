import { useState } from "react";
import api from "../services/api";
import Navbar from "../components/Navbar";

function Withdraw() {
  const [accountId, setAccountId] = useState("");
  const [amount, setAmount] = useState("");
  const [remarks, setRemarks] = useState("");
  const [message, setMessage] = useState("");

  const handleWithdraw = async (e) => {
    e.preventDefault();
    try {
      await api.post("/accounts/withdraw", {
        accountId: Number(accountId),
        amount: Number(amount),
        remarks
      });
      setMessage("Withdrawal successful!");
      setAccountId("");
      setAmount("");
      setRemarks("");
    } catch (error) {
      setMessage(error.response?.data?.error || "Error withdrawing funds");
    }
  };

  return (
    <div>
      <Navbar />
      <div className="container">
        <div className="card">
          <h2>Withdraw Funds</h2>
          {message && <p style={{ marginBottom: "1rem" }}>{message}</p>}
          <form onSubmit={handleWithdraw}>
            <input
              type="number"
              placeholder="Account ID"
              value={accountId}
              onChange={(e) => setAccountId(e.target.value)}
              required
            />
            <input
              type="number"
              placeholder="Amount"
              step="0.01"
              value={amount}
              onChange={(e) => setAmount(e.target.value)}
              required
            />
            <input
              type="text"
              placeholder="Remarks (optional)"
              value={remarks}
              onChange={(e) => setRemarks(e.target.value)}
            />
            <button type="submit">Withdraw</button>
          </form>
        </div>
      </div>
    </div>
  );
}

export default Withdraw;
