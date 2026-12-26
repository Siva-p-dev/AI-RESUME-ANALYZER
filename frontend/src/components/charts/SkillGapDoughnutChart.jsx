import { ResponsiveContainer, PieChart, Pie, Cell, Tooltip, Legend } from 'recharts';
import { PieChart as PieIcon } from 'lucide-react';
import ChartCard from './ChartCard';

const COLORS = ['#3E7B5E', '#B47B38'];

export default function SkillGapDoughnutChart({ existingCount = 0, missingCount = 0 }) {
  const total = existingCount + missingCount;
  const data = [
    { name: 'Existing Skills', value: existingCount },
    { name: 'Missing Skills', value: missingCount }
  ];

  return (
    <ChartCard
      title="Skill Gap Overview"
      subtitle="Comparison of verified resume skills vs identified skill gaps"
      icon={PieIcon}
      isEmpty={total === 0}
      emptyMessage="Analyze a resume to compare existing skills and skill gaps."
    >
      <div style={{ width: '100%', height: 260 }}>
        <ResponsiveContainer width="100%" height="100%">
          <PieChart>
            <Pie
              data={data}
              cx="50%"
              cy="48%"
              innerRadius={56}
              outerRadius={86}
              paddingAngle={3}
              dataKey="value"
            >
              {data.map((entry, idx) => (
                <Cell key={entry.name} fill={COLORS[idx % COLORS.length]} />
              ))}
            </Pie>
            <Tooltip
              formatter={(value, name) => [`${value} skills`, name]}
              contentStyle={{
                background: '#FFFFFF',
                border: '1px solid #E5E8EC',
                borderRadius: '8px',
                fontSize: '0.85rem'
              }}
            />
            <Legend wrapperStyle={{ fontSize: '0.82rem' }} />
          </PieChart>
        </ResponsiveContainer>
      </div>
    </ChartCard>
  );
}
