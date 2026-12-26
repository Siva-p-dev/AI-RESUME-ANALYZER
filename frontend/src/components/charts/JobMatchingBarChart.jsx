import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend
} from 'recharts';
import { Briefcase } from 'lucide-react';
import ChartCard from './ChartCard';

export default function JobMatchingBarChart({ recommendedJobs = [] }) {
  const topFive = recommendedJobs.slice(0, 5).map((job) => {
    const matched = (job.matchingSkills || []).length;
    const missing = (job.missingSkills || []).length;
    const total = matched + missing;
    const pct = total > 0 ? Math.round((matched / total) * 100) : 0;
    return {
      role: job.jobTitle.length > 24 ? `${job.jobTitle.slice(0, 22)}…` : job.jobTitle,
      fullRole: job.jobTitle,
      matchPercentage: pct
    };
  });

  return (
    <ChartCard
      title="Top 5 Recommended Roles Match"
      subtitle="Skill alignment percentage across recommended career paths"
      icon={Briefcase}
      isEmpty={topFive.length === 0}
      emptyMessage="Analyze a resume to see matching percentages for recommended roles."
    >
      <div style={{ width: '100%', height: 270 }}>
        <ResponsiveContainer width="100%" height="100%">
          <BarChart data={topFive} layout="vertical" margin={{ top: 6, right: 20, left: 10, bottom: 6 }}>
            <CartesianGrid strokeDasharray="3 3" stroke="#E5E8EC" horizontal={false} />
            <XAxis type="number" domain={[0, 100]} tick={{ fill: '#616E7C', fontSize: 11 }} />
            <YAxis type="category" dataKey="role" width={130} tick={{ fill: '#1F2933', fontSize: 11 }} />
            <Tooltip
              formatter={(value, _name, item) => [`${value}%`, item?.payload?.fullRole || 'Match']}
              contentStyle={{
                background: '#FFFFFF',
                border: '1px solid #E5E8EC',
                borderRadius: '8px',
                fontSize: '0.85rem'
              }}
            />
            <Legend wrapperStyle={{ fontSize: '0.82rem' }} />
            <Bar dataKey="matchPercentage" name="Match (%)" fill="#374759" radius={[0, 6, 6, 0]} barSize={22} />
          </BarChart>
        </ResponsiveContainer>
      </div>
    </ChartCard>
  );
}
