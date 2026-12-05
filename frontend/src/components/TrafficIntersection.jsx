function carCount(value, maximum) {
  const traffic = Number(value);
  if (!Number.isFinite(traffic) || traffic <= 0 || maximum <= 0) return 0;
  return Math.min(6, Math.max(1, Math.ceil((traffic / maximum) * 6)));
}

function Signal({ x, y, label, active }) {
  return <g className="intersection-signal" transform={`translate(${x} ${y})`} aria-label={`${label} signal ${active ? 'green' : 'red'}`}>
    <rect width="28" height="52" rx="7" fill="#101923" stroke="#65788e" strokeWidth="1.5" />
    <circle cx="14" cy="10" r="5" fill={active ? '#283b34' : '#ff5b66'} />
    <circle cx="14" cy="26" r="5" fill="#4a3c26" />
    <circle cx="14" cy="42" r="5" fill={active ? '#48e2a4' : '#25433b'} />
    <text x="14" y="64" textAnchor="middle" fill="#cad6e4" fontSize="9" fontWeight="700">{label}</text>
  </g>;
}

function Car({ x, y, horizontal = false, direction }) {
  const width = horizontal ? 24 : 15;
  const height = horizontal ? 15 : 24;
  return <g className={`intersection-car car-${direction}`} transform={`translate(${x} ${y})`}>
    <rect width={width} height={height} rx="4" fill="#cbd8e6" stroke="#f4f8fc" strokeWidth="1" />
    <rect x={horizontal ? 7 : 3} y={horizontal ? 3 : 7} width={horizontal ? 10 : 9} height={horizontal ? 9 : 10} rx="2" fill="#536c81" />
    <circle cx={horizontal ? 3 : 3} cy={horizontal ? 3 : 4} r="1.2" fill="#f5d98a" />
    <circle cx={horizontal ? 21 : 12} cy={horizontal ? 12 : 20} r="1.2" fill="#f5d98a" />
  </g>;
}

export function TrafficIntersection({ traffic, result, directions }) {
  const maximum = Math.max(...directions.map(({ key }) => Number(traffic[key]) || 0));
  const allocations = result?.allocations;
  const selectedDirection = allocations
    ? directions.reduce((best, direction) => Number(allocations[direction.key]) > Number(allocations[best.key]) ? direction : best, directions[0])
    : null;
  const activeDirection = selectedDirection && Number(allocations[selectedDirection.key]) > 0 ? selectedDirection : null;
  const positions = {
    north: (i) => ({ x: 151 + (i % 2) * 24, y: 8 + Math.floor(i / 2) * 31 }),
    south: (i) => ({ x: 151 + (i % 2) * 24, y: 328 - Math.floor(i / 2) * 31 }),
    west: (i) => ({ x: 8 + Math.floor(i / 2) * 31, y: 151 + (i % 2) * 24, horizontal: true }),
    east: (i) => ({ x: 328 - Math.floor(i / 2) * 31, y: 151 + (i % 2) * 24, horizontal: true }),
  };

  return <section className="panel intersection-panel">
    <div className="panel-heading"><div><span className="eyebrow">LIVE INTERSECTION VIEW</span><h2>Traffic overview</h2></div><span className="step">02</span></div>
    <div className="intersection-stage">
      <svg className="intersection-svg" viewBox="0 0 360 360" role="img" aria-label="Four-way road intersection with traffic and signal lights">
        <rect x="0" y="0" width="360" height="360" rx="18" fill="#101c22" />
        <rect x="135" y="0" width="90" height="360" fill="#26323d" />
        <rect x="0" y="135" width="360" height="90" fill="#26323d" />
        <path d="M180 0V127 M180 233V360 M0 180H127 M233 180H360" stroke="#91a1af" strokeWidth="2" strokeDasharray="9 9" opacity=".65" />
        {[138, 145, 152, 159, 166, 173, 180, 187, 194, 201, 208, 215].map((x) => <rect key={`north-cross-${x}`} x={x} y="125" width="4" height="8" rx="1" fill="#d3dbe2" opacity=".7" />)}
        {[138, 145, 152, 159, 166, 173, 180, 187, 194, 201, 208, 215].map((x) => <rect key={`south-cross-${x}`} x={x} y="227" width="4" height="8" rx="1" fill="#d3dbe2" opacity=".7" />)}
        {[138, 145, 152, 159, 166, 173, 180, 187, 194, 201, 208, 215].map((y) => <rect key={`west-cross-${y}`} x="125" y={y} width="8" height="4" rx="1" fill="#d3dbe2" opacity=".7" />)}
        {[138, 145, 152, 159, 166, 173, 180, 187, 194, 201, 208, 215].map((y) => <rect key={`east-cross-${y}`} x="227" y={y} width="8" height="4" rx="1" fill="#d3dbe2" opacity=".7" />)}
        {directions.map(({ key }) => Array.from({ length: carCount(traffic[key], maximum) }, (_, i) => {
          const position = positions[key](i);
          return <Car key={`${key}-${i}`} {...position} direction={key} />;
        }))}
        <Signal x={98} y={83} label="N" active={activeDirection?.key === 'north'} />
        <Signal x={234} y={83} label="E" active={activeDirection?.key === 'east'} />
        <Signal x={234} y={225} label="S" active={activeDirection?.key === 'south'} />
        <Signal x={98} y={225} label="W" active={activeDirection?.key === 'west'} />
      </svg>
    </div>
    {activeDirection ? <div className="active-allocation"><span className="active-pulse" />Largest green allocation: <b>{activeDirection.label}</b><strong>{Number(allocations[activeDirection.key]).toFixed(1)} sec</strong></div> : <div className="active-allocation idle"><span className="active-pulse" />{result ? 'No green time allocated' : 'Optimize to display signal allocation'}</div>}
    <div className="intersection-stats">{directions.map(({ key, label, color }) => <div className="intersection-stat" key={key}>
      <span><i className="direction-dot" style={{ background: color }} />{label}</span>
      <b>{Number(traffic[key]) || 0}<small> vehicles</small></b>
      <em>{allocations ? `${Number(allocations[key]).toFixed(1)} sec green` : '— sec green'}</em>
    </div>)}</div>
  </section>;
}

export default TrafficIntersection;
