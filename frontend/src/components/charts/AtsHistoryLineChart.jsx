import {
  ResponsiveContainer,
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend
} from 'recharts';
import { TrendingUp } from 'lucide-react';
import ChartCard from './ChartCard';

export default function AtsHistoryLineChart({ history = [] }) {
  const chronological = [...history]
    .sort((a, b) => new Date(a.analyzedAt) - new Date(b.analyzedAt))
    .map((item, idx) => ({
      label: `${new Date(item.analyzedAt).toLocaleDateString(undefined, { month: 'short', day: 'numeric' })} (#${idx + 1})`,
      resumeName: item.resumeName,
      atsScore: item.atsScore,
      qualityScore: item.qualityScore
    }));

  return (
    <ChartCard
      title="ATS & Quality Score Trend"
      subtitle="Historical progression across your saved resume analyses in MySQL"
      icon={TrendingUp}
      isEmpty={chronological.length === 0}
      emptyMessage="No saved analysis history yet. Analyze a resume to start tracking progress."
    >
      <div style={{ width: '100%', height: 270 }}>
        <ResponsiveContainer width="100%" height="100%">
          <LineChart data={chronological} margin={{ top: 10, right: 18, left: -12, bottom: 5 }}>
            <CartesianGrid strokeDasharray="3 3" stroke="#E5E8EC" />
            <XAxis dataKey="label" tick={{ fill: '#616E7C', fontSize: 11 }} />
            <YAxis domain={[0, 100]} tick={{ fill: '#616E7C', fontSize: 11 }} />
            <Tooltip
              formatter={(value, name) => [`${value}%`, name]}
              labelFormatter={(label, payload) =>
                payload?.[0]?.payload?.resumeName ? `${label} · ${payload[0].payload.resumeName}` : label
              }
              contentStyle={{
                background: '#FFFFFF',
                border: '1px solid #E5E8EC',
                borderRadius: '8px',
                fontSize: '0.85rem'
              }}
            />
            <Legend wrapperStyle={{ fontSize: '0.82rem' }} />
            <Line
              type="monotone"
              dataKey="atsScore"
              name="ATS Score (%)"
              stroke="#4F637A"
              strokeWidth={2.5}
              dot={{ r: 4, fill: '#4F637A' }}
              activeDot={{ r: 6 }}
            />
            <Line
              type="monotone"
              dataKey="qualityScore"
              name="Quality Score (%)"
              stroke="#3E7B5E"
              strokeWidth={2}
              dot={{ r: 3.5, fill: '#3E7B5E' }}
            />
          </LineChart>
        </ResponsiveContainer>
      </div>
    </ChartCard>
  );
}
