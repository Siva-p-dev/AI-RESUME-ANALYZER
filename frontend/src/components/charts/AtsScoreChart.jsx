import { ResponsiveContainer, RadialBarChart, RadialBar, PolarAngleAxis, Tooltip } from 'recharts';
import { Gauge } from 'lucide-react';
import ChartCard from './ChartCard';

export default function AtsScoreChart({ score, resumeName }) {
  const hasData = typeof score === 'number' && !Number.isNaN(score);
  const clamped = hasData ? Math.max(0, Math.min(100, Math.round(score))) : 0;
  const fillColor = clamped >= 75 ? '#3E7B5E' : clamped >= 50 ? '#4F637A' : '#B47B38';
  const data = [{ name: 'ATS Score', value: clamped, fill: fillColor }];

  return (
    <ChartCard
      title="ATS Compatibility Score"
      subtitle={resumeName ? `Estimate for ${resumeName}` : 'Automated ATS-style estimate out of 100'}
      icon={Gauge}
      isEmpty={!hasData}
      emptyMessage="Analyze a resume to see your ATS compatibility score."
    >
      <div style={{ position: 'relative', width: '100%', height: 240 }}>
        <ResponsiveContainer width="100%" height="100%">
          <RadialBarChart
            cx="50%"
            cy="52%"
            innerRadius="68%"
            outerRadius="92%"
            barSize={18}
            data={data}
            startAngle={210}
            endAngle={-30}
          >
            <PolarAngleAxis type="number" domain={[0, 100]} angleAxisId={0} tick={false} />
            <RadialBar
              background={{ fill: '#E5E8EC' }}
              dataKey="value"
              cornerRadius={10}
            />
            <Tooltip
              formatter={(value) => [`${value} / 100`, 'ATS Estimate']}
              contentStyle={{
                background: '#FFFFFF',
                border: '1px solid #E5E8EC',
                borderRadius: '8px',
                fontSize: '0.85rem'
              }}
            />
          </RadialBarChart>
        </ResponsiveContainer>
        <div
          style={{
            position: 'absolute',
            inset: 0,
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            justifyContent: 'center',
            pointerEvents: 'none',
            paddingTop: '0.5rem'
          }}
        >
          <span style={{ fontSize: '2rem', fontWeight: 800, color: 'var(--text-main)' }}>{clamped}</span>
          <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)', fontWeight: 600 }}>out of 100</span>
        </div>
      </div>
    </ChartCard>
  );
}
