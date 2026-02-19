import { useEffect, useState } from 'react';
import { auditService } from '../services/api';
import type { AuditLog } from '../types';
import '../styles/AuditLogs.css';

export default function AuditLogs() {
  const [logs, setLogs] = useState<AuditLog[]>([]);
  const [loading, setLoading] = useState(true);
  const [entityFilter, setEntityFilter] = useState<string>('Employee');

  useEffect(() => {
    loadLogs();
  }, [entityFilter]);

  const loadLogs = async () => {
    setLoading(true);
    try {
      const data = await auditService.getByEntity(entityFilter);
      setLogs(data);
    } catch (error) {
      console.error('Failed to load audit logs:', error);
      alert('Failed to load audit logs');
    } finally {
      setLoading(false);
    }
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleString();
  };

  const formatValue = (value: string | null) => {
    if (!value) return 'N/A';
    try {
      const parsed = JSON.parse(value);
      return JSON.stringify(parsed, null, 2);
    } catch {
      return value;
    }
  };

  if (loading) {
    return <div className="loading">Loading...</div>;
  }

  return (
    <div className="audit-logs-page">
      <div className="page-header">
        <h1>Audit Logs</h1>
        <div className="filter-group">
          <label>Entity:</label>
          <select value={entityFilter} onChange={(e) => setEntityFilter(e.target.value)}>
            <option value="Employee">Employee</option>
            <option value="Department">Department</option>
          </select>
        </div>
      </div>

      <div className="logs-container">
        {logs.length === 0 ? (
          <div className="no-data">No audit logs found</div>
        ) : (
          logs.map((log) => (
            <div key={log.id} className="log-card">
              <div className="log-header">
                <span className={`operation-badge ${log.operation.toLowerCase()}`}>
                  {log.operation}
                </span>
                <span className="log-time">{formatDate(log.timestamp)}</span>
              </div>
              <div className="log-details">
                <p><strong>Entity:</strong> {log.entityName} (ID: {log.entityId})</p>
                <p><strong>Performed By:</strong> {log.performedBy}</p>
              </div>
              {log.oldValue && (
                <div className="log-value">
                  <strong>Old Value:</strong>
                  <pre>{formatValue(log.oldValue)}</pre>
                </div>
              )}
              {log.newValue && (
                <div className="log-value">
                  <strong>New Value:</strong>
                  <pre>{formatValue(log.newValue)}</pre>
                </div>
              )}
            </div>
          ))
        )}
      </div>
    </div>
  );
}
