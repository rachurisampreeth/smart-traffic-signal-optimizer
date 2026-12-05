/** Active model description for the constrained proportional allocation prototype. */
export const ALGORITHM_DETAILS = {
  projectTitle: 'Smart Traffic Signal Optimizer',
  algorithm: 'Proportional Allocation',
  designTechnique: 'Constrained Proportional Allocation',
  benefitFormula: 'totalBenefit = Σ(traffic_i × allocatedTime_i)',
  ratioFormula: 'trafficRatio_i = traffic_i / totalTraffic',
  complexity: { time: 'O(n)', space: 'O(n)', n: '4 traffic directions' },
  workflow: [
    'Calculate each direction’s share of the full available green-time budget.',
    'Keep proportional shares unchanged when all meet the minimum.',
    'Fix shares below the minimum and iteratively redistribute the remainder among unfixed directions.',
    'When total traffic is zero, divide available time equally among all directions.',
  ],
  distinction: 'This is constrained proportional allocation, not the classical Fractional Knapsack algorithm.',
  disclaimer: 'Academic optimization prototype; a real controller needs additional safety intervals, pedestrian, waiting-time, and intersection constraints.',
};
