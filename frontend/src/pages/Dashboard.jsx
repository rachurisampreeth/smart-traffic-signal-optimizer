import { useTrafficOptimizer } from '../hooks/useTrafficOptimizer';
import { TrafficIntersection } from '../components/TrafficIntersection';

const DIRECTIONS = [
  { key: 'north', label: 'North', color: '#38bdf8' },
  { key: 'south', label: 'South', color: '#a78bfa' },
  { key: 'east', label: 'East', color: '#34d399' },
  { key: 'west', label: 'West', color: '#fbbf24' },
];
const seconds = (n) => Number(n || 0).toFixed(1);

export function Dashboard() {
  const optimizer = useTrafficOptimizer();
  const { traffic, setTraffic, availableGreenTime, setAvailableGreenTime, minimumGreenTime, setMinimumGreenTime, maximumGreenTime, setMaximumGreenTime, serviceRateVehiclesPerSecond, setServiceRateVehiclesPerSecond, result, loading, error, optimize } = optimizer;

  return <main className="dashboard">
    <header className="topbar"><svg className="signal-mark" width="20" height="30" viewBox="0 0 20 30" fill="none" aria-hidden="true"><rect x="2.5" y="1.5" width="15" height="25" rx="5" fill="#172334" stroke="#52647b"/><circle cx="10" cy="7" r="2.5" fill="#fb6471"/><circle cx="10" cy="14" r="2.5" fill="#f5bd4f"/><circle cx="10" cy="21" r="2.5" fill="#42d6b1"/><path d="M10 26.5v2" stroke="#718097" strokeWidth="2" strokeLinecap="round"/></svg><h1>Smart Traffic Signal Optimizer</h1></header>
    <div className="workspace">
      <section className="panel input-panel">
        <div className="panel-heading"><div><span className="eyebrow">TRAFFIC DEMAND</span><h2>Intersection inputs</h2></div><span className="step">01</span></div>
        <div className="traffic-inputs">{DIRECTIONS.map(({ key, label, color }) => <label className="field" key={key}>
          <span><i className="direction-dot" style={{ background: color }} />{label} traffic</span>
          <div className="input-wrap"><input type="number" min="0" step="any" value={traffic[key]} onChange={(e) => setTraffic((prev) => ({ ...prev, [key]: e.target.value }))} placeholder="0" /><small>vehicles</small></div>
        </label>)}</div>
        <div className="time-inputs">
          <label className="field"><span>Available green time</span><div className="input-wrap"><input type="number" min="0.01" step="any" value={availableGreenTime} onChange={(e) => setAvailableGreenTime(e.target.value)} /><small>sec</small></div></label>
          <label className="field"><span>Minimum per direction</span><div className="input-wrap"><input type="number" min="0" step="any" value={minimumGreenTime} onChange={(e) => setMinimumGreenTime(e.target.value)} /><small>sec</small></div></label>
          <label className="field"><span>Maximum per direction</span><div className="input-wrap"><input type="number" min="0" step="any" value={maximumGreenTime} onChange={(e) => setMaximumGreenTime(e.target.value)} placeholder="Full cycle" /><small>sec</small></div></label>
          <label className="field"><span>Vehicle Service Rate (vehicles/sec)</span><div className="input-wrap"><input type="number" min="0" step="any" value={serviceRateVehiclesPerSecond} onChange={(e) => setServiceRateVehiclesPerSecond(e.target.value)} /><small>veh/sec</small></div><small>Illustrative simulation assumption</small></label>
        </div>
        <div className="reserve-note"><span className="reserve-icon">✓</span><span>Guarantees at least <b>{minimumGreenTime || 0} sec</b> to each direction</span></div>
        <button className="optimize-button" onClick={optimize} disabled={loading}>{loading ? 'OPTIMIZING…' : 'OPTIMIZE SIGNAL'}<span>→</span></button>
        {error && <div className="error-message" role="alert">{error}</div>}
      </section>

      <TrafficIntersection traffic={traffic} result={result} directions={DIRECTIONS} />

      <section className="panel result-panel">
        <div className="panel-heading"><div><span className="eyebrow">GREEN-TIME DISTRIBUTION</span><h2>Allocation result</h2></div><span className="step">03</span></div>
        <div className="algo-row"><span className="algo-chip">{result?.algorithmName || 'Fractional Knapsack'}</span><span className="greedy-label"><i /> {result?.designTechnique || 'Queue-Saturated Bounded Fractional Knapsack'}{result ? ` · ${Number(result.serviceRateVehiclesPerSecond).toFixed(2)} veh/sec` : ''}</span></div>
        {result ? <>
          <div className="distribution">{DIRECTIONS.map(({ key, label, color }) => {
            const allocation = Number(result.allocations[key] || 0);
            const width = result.availableGreenTime ? allocation / result.availableGreenTime * 100 : 0;
            const noExtraTimeEligible = Number(result.remainingVehicles[key]) <= 0 || allocation >= result.maximumGreenTime;
            return <div className="allocation-row" key={key}><div className="allocation-label"><span className="allocation-direction"><i className="direction-dot" style={{ background: color }} />{label}<small className="traffic-count">{Number(traffic[key]) || 0} waiting · {seconds(result.estimatedVehiclesServed[key])} estimated served · {seconds(result.remainingVehicles[key])} remain</small><small className="traffic-count">Min {seconds(result.minimumGreenTime)} sec · max {seconds(result.maximumGreenTime)} sec · weighted score/sec {Number(result.ratios[key] || 0).toFixed(2)}{noExtraTimeEligible ? ' · no extra time eligible' : ''}</small></span><b>{seconds(allocation)} <small>sec</small></b></div><div className="bar-track"><div className="bar-fill" style={{ width: `${width}%`, background: color }} /></div></div>;
          })}</div>
          <div className="summary-grid"><div className="summary-item"><span>Available</span><b>{seconds(result.availableGreenTime)} <small>sec</small></b></div><div className="summary-item"><span>Allocated</span><b>{seconds(result.totalAllocatedTime)} <small>sec</small></b></div><div className="summary-item"><span>Remaining</span><b>{seconds(result.remainingTime)} <small>sec</small></b></div><div className="summary-item benefit"><span>Estimated vehicles served</span><b>{seconds(Object.values(result.estimatedVehiclesServed).reduce((total, count) => total + count, 0))}</b></div></div>
        </> : <div className="empty-result"><div className="empty-icon">↗</div><b>Your allocation will appear here</b><span>Enter traffic demand and optimize to divide the available green time.</span></div>}
      </section>
    </div>
  </main>;
}

export default Dashboard;
