import { useState, useEffect } from "react";
import api from "../services/api";
import Navbar from "../components/Navbar";

function Dashboard() {
  const [customers, setCustomers] = useState([]);
  const [accounts, setAccounts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      setLoading(true);
      setError("");
      const [customersRes, accountsRes] = await Promise.all([
        api.get("/customers"),
        api.get("/accounts")
      ]);
      setCustomers(customersRes.data);
      setAccounts(accountsRes.data);
    } catch (error) {
      console.error("Error loading data:", error);
      setError(
        "Could not connect to backend. Please make sure the Spring Boot server is running on http://localhost:8080"
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <Navbar />
      <div className="container">
        <div className="card">
          <h1>Smart Banking System - Dashboard</h1>
        </div>

        {error && (
          <div className="card" style={{ backgroundColor: "#fee", borderColor: "#f99" }}>
            <h3 style={{ color: "#c00" }}>Error</h3>
            <p>{error}</p>
            <button onClick={loadData} style={{ marginTop: "1rem" }}>Retry</button>
          </div>
        )}

        {loading && (
          <div className="card">
            <p>Loading data...</p>
          </div>
        )}

        {!loading && !error && (
          <>
            <div className="card">
              <h2>Customers ({customers.length})</h2>
              <ul>
                {customers.map(customer => (
                  <li key={customer.id}>{customer.fullName} - {customer.email}</li>
                ))}
              </ul>
            </div>

            <div className="card">
              <h2>Accounts ({accounts.length})</h2>
              <table>
                <thead>
                  <tr>
                    <th>Account Number</th>
                    <th>Type</th>
                    <th>Balance</th>
                  </tr>
                </thead>
                <tbody>
                  {accounts.map(account => (
                    <tr key={account.id}>
                      <td>{account.accountNumber}</td>
                      <td>{account.accountType}</td>
                      <td>${account.balance}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </>
        )}
      </div>
    </div>
  );
}

export default Dashboard;
