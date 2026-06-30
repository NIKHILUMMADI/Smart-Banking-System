import { useState, useEffect } from "react";
import api from "../services/api";
import Navbar from "../components/Navbar";

function Transactions() {
  const [transactions, setTransactions] = useState([]);
  const [accountNumber, setAccountNumber] = useState("");
  const [viewAll, setViewAll] = useState(true);

  useEffect(() => {
    loadAllTransactions();
  }, []);

  const loadAllTransactions = async () => {
    try {
      const res = await api.get("/transactions");
      setTransactions(res.data);
      setViewAll(true);
    } catch (error) {
      console.error("Error loading transactions:", error);
    }
  };

  const loadAccountTransactions = async (e) => {
    e.preventDefault();
    if (!accountNumber) {
      loadAllTransactions();
      return;
    }
    try {
      const res = await api.get(`/transactions/history/${accountNumber}`);
      setTransactions(res.data);
      setViewAll(false);
    } catch (error) {
      console.error("Error loading transactions:", error);
    }
  };

  return (
    <div>
      <Navbar />
      <div className="container">
        <div className="card">
          <h2>Transactions</h2>
          <form onSubmit={loadAccountTransactions} style={{ marginBottom: "1rem" }}>
            <input
              type="text"
              placeholder="Account Number to filter (leave empty for all)"
              value={accountNumber}
              onChange={(e) => setAccountNumber(e.target.value)}
            />
            <button type="submit" style={{ marginLeft: "1rem" }}>Filter</button>
            <button
              type="button"
              onClick={loadAllTransactions}
              style={{ marginLeft: "1rem", backgroundColor: "#95a5a6" }}
            >
              View All
            </button>
          </form>
          <table>
            <thead>
              <tr>
                <th>Transaction Ref</th>
                <th>From</th>
                <th>To</th>
                <th>Type</th>
                <th>Amount</th>
                <th>Remarks</th>
                <th>Date</th>
              </tr>
            </thead>
            <tbody>
              {transactions.map(tx => (
                <tr key={tx.id}>
                  <td>{tx.transactionReference}</td>
                  <td>{tx.fromAccountNumber}</td>
                  <td>{tx.toAccountNumber}</td>
                  <td>{tx.transactionType}</td>
                  <td>${tx.amount}</td>
                  <td>{tx.remarks}</td>
                  <td>{tx.createdAt}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}

export default Transactions;
