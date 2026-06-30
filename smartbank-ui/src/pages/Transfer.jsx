import { useState } from "react";
import api from "../services/api";
import Navbar from "../components/Navbar";

function Transfer() {
  const [sourceAccountId, setSourceAccountId] = useState("");
  const [beneficiaryId, setBeneficiaryId] = useState("");
  const [amount, setAmount] = useState("");
  const [remarks, setRemarks] = useState("");
  const [message, setMessage] = useState("");

  const handleTransfer = async (e) => {
    e.preventDefault();
    try {
      await api.post("/accounts/transfer", {
        sourceAccountId: Number(sourceAccountId),
        beneficiaryId: Number(beneficiaryId),
        amount: Number(amount),
        remarks
      });
      setMessage("Transfer successful!");
      setSourceAccountId("");
      setBeneficiaryId("");
      setAmount("");
      setRemarks("");
    } catch (error) {
      setMessage(error.response?.data?.error || "Error transferring funds");
    }
  };

  return (
    <div>
      <Navbar />
      <div className="container">
        <div className="card">
          <h2>Transfer Funds</h2>
          {message && <p style={{ marginBottom: "1rem" }}>{message}</p>}
          <form onSubmit={handleTransfer}>
            <input
              type="number"
              placeholder="Source Account ID"
              value={sourceAccountId}
              onChange={(e) => setSourceAccountId(e.target.value)}
              required
            />
            <input
              type="number"
              placeholder="Beneficiary ID"
              value={beneficiaryId}
              onChange={(e) => setBeneficiaryId(e.target.value)}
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
            <button type="submit">Transfer</button>
          </form>
        </div>
      </div>
    </div>
  );
}

export default Transfer;
