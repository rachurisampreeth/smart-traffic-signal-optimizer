import { useState } from 'react';
import { postOptimizeSignal } from '../services/api';

const DIRECTIONS = ['north', 'south', 'east', 'west'];

export function useTrafficOptimizer() {
  const [traffic, setTraffic] = useState(Object.fromEntries(DIRECTIONS.map((d) => [d, ''])));
  const [availableGreenTime, setAvailableGreenTime] = useState('');
  const [minimumGreenTime, setMinimumGreenTime] = useState('5');
  const [maximumGreenTime, setMaximumGreenTime] = useState('');
 const [serviceRateVehiclesPerSecond, setServiceRateVehiclesPerSecond] = useState('0.5');
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  async function optimize() {
    setError('');
    setResult(null);
    const fields = { ...traffic, availableGreenTime, minimumGreenTime };
    for (const [name, raw] of Object.entries(fields)) {
      if (raw === '' || !Number.isFinite(Number(raw))) {
        setError(`${name} is required and must be a number.`);
        return;
      }
    }
    const input = Object.fromEntries(Object.entries(fields).map(([k, v]) => [k, Number(v)]));
    const maximum = maximumGreenTime === '' ? input.availableGreenTime : Number(maximumGreenTime);
    if (!Number.isFinite(maximum) || maximum < input.minimumGreenTime || maximum > input.availableGreenTime) {
      setError('Maximum green time must be between the minimum green time and available green time.');
      return;
    }
    input.maximumGreenTime = maximum;
    const serviceRate = Number(serviceRateVehiclesPerSecond);
    if (serviceRateVehiclesPerSecond === '' || !Number.isFinite(serviceRate) || serviceRate <= 0) {
      setError('Vehicle service rate must be a number greater than zero.');
      return;
    }
    input.serviceRateVehiclesPerSecond = serviceRate;
    for (const direction of DIRECTIONS) {
      if (input[direction] < 0) { setError('Traffic values must be non-negative.'); return; }
    }
    if (input.availableGreenTime <= 0) { setError('Available green time must be greater than zero.'); return; }
    if (input.minimumGreenTime < 0) { setError('Minimum green time cannot be negative.'); return; }
    setLoading(true);
    try {
      const data = await postOptimizeSignal({ ...input, algorithm: 'FRACTIONAL_KNAPSACK' });
      if (data?.algorithmName !== 'Fractional Knapsack'
          || !Number.isFinite(data.minimumGreenTime)
          || !Number.isFinite(data.maximumGreenTime)
          || Math.abs(data.maximumGreenTime - maximum) > 1e-9
          || !Number.isFinite(data.serviceRateVehiclesPerSecond)
          || Math.abs(data.serviceRateVehiclesPerSecond - serviceRate) > 1e-9
          || !data.allocations
          || !data.estimatedVehiclesServed
          || !data.remainingVehicles
          || !data.ratios
          || DIRECTIONS.some((direction) => !Number.isFinite(data.allocations[direction])
            || !Number.isFinite(data.ratios[direction])
            || !Number.isFinite(data.estimatedVehiclesServed[direction])
            || !Number.isFinite(data.remainingVehicles[direction]))) {
          throw new Error('The backend response is outdated, ignored the requested maximum, or is invalid. Restart the backend on port 1000 and try again.');
      }
      setResult(data);
    } catch (err) {
      setError(err.message || 'Optimization request failed.');
    } finally { setLoading(false); }
  }

  return { traffic, setTraffic, availableGreenTime, setAvailableGreenTime, minimumGreenTime, setMinimumGreenTime, maximumGreenTime, setMaximumGreenTime, serviceRateVehiclesPerSecond, setServiceRateVehiclesPerSecond, result, loading, error, optimize };
}
