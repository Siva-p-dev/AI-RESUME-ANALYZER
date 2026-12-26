export default function ChartCard({ title, subtitle, icon: Icon, children, emptyMessage, isEmpty }) {
  return (
    <div
      className="card"
      style={{
        background: '#FFFFFF',
        borderRadius: '14px',
        boxShadow: '0 4px 16px rgba(31, 41, 51, 0.05)',
        border: '1px solid var(--border)',
        display: 'flex',
        flexDirection: 'column',
        gap: '0.75rem',
        minWidth: 0
      }}
    >
      <div style={{ display: 'flex', alignItems: 'flex-start', justifyContent: 'space-between', gap: '0.75rem' }}>
        <div>
          <h3 style={{ fontSize: '1.04rem', fontWeight: 700, color: 'var(--text-main)', display: 'flex', alignItems: 'center', gap: '0.45rem' }}>
            {Icon && <Icon size={18} color="var(--primary)" />}
            {title}
          </h3>
          {subtitle && (
            <p style={{ fontSize: '0.82rem', color: 'var(--text-muted)', marginTop: '0.15rem' }}>
              {subtitle}
            </p>
          )}
        </div>
      </div>

      {isEmpty ? (
        <div
          style={{
            height: '240px',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            textAlign: 'center',
            padding: '1.25rem',
            background: 'var(--background)',
            borderRadius: '10px',
            color: 'var(--text-muted)',
            fontSize: '0.9rem'
          }}
        >
          {emptyMessage || 'No analysis data available yet.'}
        </div>
      ) : (
        <div style={{ width: '100%', minWidth: 0 }}>{children}</div>
      )}
    </div>
  );
}
