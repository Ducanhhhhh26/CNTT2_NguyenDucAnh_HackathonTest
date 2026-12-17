import { useEffect, useState } from "react";

const money = n => n.toLocaleString("vi-VN") + " đ";
const INITIAL_FORM = {
  petName: "",
  ownerName: "",
  kennelType: "SMALL",
  checkInDate: "2026-12-24",
  nights: 2,
};

export default function App() {
  const [today, setToday] = useState("...");
  const [stays, setStays] = useState([]);
  const [form, setForm] = useState(INITIAL_FORM);
  const [statusFilter, setStatusFilter] = useState("");
  const [petNameFilter, setPetNameFilter] = useState("");
  const [reportDate, setReportDate] = useState("2026-12-26");
  const [banner, setBanner] = useState(null);

  useEffect(() => {
    fetch("/api/health")
      .then((res) => res.json())
      .then((data) => setToday(data.today || "2026-12-20"))
      .catch(() => setBanner({ type: "err", text: "Chưa kết nối được Backend tại cổng 8080." }));
  }, []);

  const [busy, setBusy] = useState(false);

  async function request(path, options) {
    const response = await fetch("/api/stays" + path, options);
    const data = await response.json();
    if (!response.ok) throw new Error(data.error || "Có lỗi khi xử lý đơn");
    return data;
  }

  async function load(name = "", status = "") {
    const query = new URLSearchParams({petName: name});
    if (status) query.set("status", status);
    const data = await request("?" + query);
    setStays(data);
    setReport(null);
  }

  useEffect(() => {
    load().catch(error => setBanner({type:"err", text:error.message}));
  }, []);

  async function run(action, message) {
    setBusy(true);
    setBanner(null);
    try {
      await action();
      if (message) setBanner({type:"ok", text:message});
    } catch (error) {
      setBanner({type:"err", text:error.message});
    } finally {
      setBusy(false);
    }
  }

  function createStay() {
    run(async () => {
      await request("", {method:"POST", headers:{"Content-Type":"application/json"},
        body:JSON.stringify({...form, nights:Number(form.nights)})});
      setForm(INITIAL_FORM);
      setPetNameFilter("");
      setStatusFilter("");
      await load();
    }, "Đã tạo đơn lưu trú");
  }

  function cancelStay(id) {
    if (!window.confirm("Huỷ đơn #" + id + "?")) return;
    run(async () => {
      await request("/" + id + "/cancel", {method:"PATCH"});
      await load(petNameFilter, statusFilter);
    }, "Đã huỷ đơn #" + id);
  }

  const [panel, setPanel] = useState(null);
  const [report, setReport] = useState(null);

  function showHistory(stay) {
    run(async () => {
      const history = await request("/" + stay.id + "/history");
      setPanel({stay, action:"history", history});
    });
  }

  function submitAction(event) {
    event.preventDefault();
    const {stay, action} = panel;
    const body = Object.fromEntries(new FormData(event.currentTarget));
    run(async () => {
      const data = await request("/" + stay.id + "/" + action, {
        method:"PATCH", headers:{"Content-Type":"application/json"}, body:JSON.stringify(body)
      });
      if (action === "reschedule") {
        setPanel({...data, action:"history"});
        setBanner({type:"ok", text:"Đã đổi lịch. Phí lần này " + money(data.fee)});
      } else {
        setPanel(null);
        setBanner({type:"ok", text:"Đã thanh toán " + money(data.finalAmount)});
      }
      await load(petNameFilter, statusFilter);
    });
  }

  function showReport() {
    run(async () => {
      const response = await fetch("/api/reports/daily?date=" + reportDate);
      const data = await response.json();
      if (!response.ok) throw new Error(data.error);
      setReport(data);
    });
  }

  return (
    <div>
      <h1>PawCare - Quản lý lịch lưu trú thú cưng</h1>
      <div className="meta">Ngày hệ thống (TODAY): {today}</div>

      {banner && !panel && <div className={`banner ${banner.type}`}>{banner.text}</div>}

      <div className="card">
        <h3>Tạo đơn lưu trú mới</h3>
        <form
          className="form-grid"
          onSubmit={(e) => {
            e.preventDefault();
            createStay();
          }}
        >
          <input
            placeholder="Tên thú cưng"
            value={form.petName}
            onChange={(e) => setForm({ ...form, petName: e.target.value })}
            required
          />
          <input
            placeholder="Tên chủ nuôi"
            value={form.ownerName}
            onChange={(e) => setForm({ ...form, ownerName: e.target.value })}
            required
          />
          <select
            value={form.kennelType}
            onChange={(e) => setForm({ ...form, kennelType: e.target.value })}
          >
            <option value="SMALL">Chuồng SMALL (200.000/đêm)</option>
            <option value="LARGE">Chuồng LARGE (250.000/đêm)</option>
          </select>
          <input
            type="date"
            value={form.checkInDate}
            onChange={(e) => setForm({ ...form, checkInDate: e.target.value })}
            required
          />
          <input
            type="number"
            min="1"
            max="30"
            value={form.nights}
            onChange={(e) => setForm({ ...form, nights: e.target.value })}
            required
          />
          <button disabled={busy} type="submit">Đặt lịch</button>
        </form>
      </div>

      <div className="card">
        <h3>Danh sách đơn lưu trú</h3>
        <div className="filter-row">
          <input
            placeholder="Tìm theo tên thú cưng..."
            value={petNameFilter}
            onChange={(e) => setPetNameFilter(e.target.value)}
          />
          <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
            <option value="">Tất cả trạng thái</option>
            <option value="BOOKED">BOOKED</option>
            <option value="CANCELLED">CANCELLED</option>
            <option value="COMPLETED">COMPLETED</option>
          </select>
          <button disabled={busy} type="button" onClick={() => run(() => load(petNameFilter, statusFilter))}>
            Lọc
          </button>
        </div>

        <div className="scroll"><table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Thú cưng</th>
              <th>Chủ nuôi</th>
              <th>Chuồng</th>
              <th>Ngày nhận</th>
              <th>Số đêm</th>
              <th>Tổng tiền</th>
              <th>Phí đổi</th>
              <th>Số lần đổi</th>
              <th>Trạng thái</th>
              <th>Thao tác</th>
            </tr>
          </thead>
          <tbody>
            {stays.length === 0 ? (
              <tr>
                <td colSpan="11">Không có đơn phù hợp.</td>
              </tr>
            ) : (
              stays.map((stay) => (
                <tr key={stay.id}>
                  <td>{stay.id}</td>
                  <td>{stay.petName}</td>
                  <td>{stay.ownerName}</td>
                  <td>{stay.kennelType}</td>
                  <td>{stay.checkInDate}</td>
                  <td>{stay.nights}</td>
                  <td>{stay.totalPrice.toLocaleString("vi-VN")} đ</td>
                  <td>{stay.totalFee || 0}</td>
                  <td>{stay.rescheduleCount || 0}</td>
                  <td>{stay.status}</td>
                  <td><div className="actions">
                    {stay.status === "BOOKED" && <>
                      <button disabled={busy || stay.rescheduleCount >= 2} onClick={() => (setBanner(null),setPanel({stay,action:"reschedule"}))}>Đổi lịch</button>
                      <button disabled={busy} onClick={() => (setBanner(null),setPanel({stay,action:"complete"}))}>Hoàn tất</button>
                      <button className="cancel" disabled={busy} onClick={() => cancelStay(stay.id)}>Huỷ</button>
                    </>}
                    <button className="secondary" disabled={busy} onClick={() => showHistory(stay)}>Lịch sử</button>
                    {stay.status === "COMPLETED" && <small>Giảm {money(stay.discount)} · Thu {money(stay.finalAmount)}</small>}
                  </div></td>
                </tr>
              ))
            )}
          </tbody>
        </table></div>
      </div>

      <div className="card">
        <h3>Báo cáo công suất và doanh thu theo ngày</h3>
        <div className="filter-row">
          <input type="date" value={reportDate} onChange={(e) => {setReportDate(e.target.value); setReport(null)}} />
          <button disabled={busy} type="button" onClick={() => showReport()}>
            Xem báo cáo
          </button>
        </div>
        {report && <section>
          <h4>Ngày {report.date} · {report.completedCount} đơn hoàn tất</h4>
          <div className="metrics">
            {["small","large"].map(type => <div key={type}>{type.toUpperCase()} · Đã dùng {report[type].used}/4
              <strong>Còn {report[type].remaining} chỗ</strong></div>)}
            {Object.entries({totalPrice:"Tiền lưu trú",totalFee:"Phí đổi",discount:"Giảm giá",finalAmount:"Thực thu"})
              .map(([key,label]) => <div key={key}>{label}<strong>{money(report[key])}</strong></div>)}
          </div>
        </section>}
      </div>
      {panel && <div className="overlay" onKeyDown={e => {
        if (e.key === "Escape" && !busy) setPanel(null);
      }}>
        <section role="dialog" aria-modal="true" className="card dialog">
          <h3>{{history:"Lịch sử đổi lịch",complete:"Hoàn tất đơn",reschedule:"Đổi lịch"}[panel.action]} · #{panel.stay.id} {panel.stay.petName}</h3>
          <p>{panel.stay.checkInDate} · {panel.stay.kennelType} · {panel.stay.nights} đêm</p>
          {banner && <div role="status" className={"banner "+banner.type}>{banner.text}</div>}
          {panel.action === "history" ? <>
            {!panel.history.length && <p>Chưa có lần đổi nào.</p>}
            {panel.history.map(log => <article key={log.id}>
              <strong>{log.oldDate} → {log.newDate}</strong>
              <p>Thực hiện {log.actionDate} · Báo trước {log.daysBefore} ngày · Phí {money(log.fee)}</p>
            </article>)}
          </> : <form onSubmit={submitAction}>
            {panel.action === "reschedule" ?
              <label>Ngày nhận mới <input autoFocus required type="date" min={today} name="newDate" /></label> :
              <><p>Tiền lưu trú {money(panel.stay.totalPrice)} + phí đổi {money(panel.stay.totalFee)}</p>
              <label>Mã ưu đãi <input autoFocus name="loyaltyCode" placeholder="Không bắt buộc" /></label></>}
            <p><button disabled={busy}>Xác nhận {panel.action === "complete" ? "thanh toán" : "đổi lịch"}</button></p>
          </form>}
          <button disabled={busy} className="secondary" onClick={() => setPanel(null)}>Đóng</button>
        </section>
      </div>}

    </div>
  );
}