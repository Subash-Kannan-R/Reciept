import type { ConsolidationResponse } from "../types/dhanam";

function formatAmount(n: number): string {
  return n.toLocaleString("en-IN");
}

interface SectionProps {
  title: string;
  columns: string[];
  rows: ConsolidationResponse["receiptRows"];
  totals: number[];
}

function Section({ title, columns, rows, totals }: SectionProps) {
  return (
    <div className="overflow-x-auto rounded-lg border border-slate-200">
      <table className="min-w-full divide-y divide-slate-200 text-sm">
        <thead className="bg-slate-50">
          <tr>
            <th colSpan={2 + columns.length} className="px-4 py-2 text-left font-semibold text-slate-700">
              {title}
            </th>
          </tr>
          <tr>
            <th className="px-3 py-2 text-left font-medium text-slate-500 w-16">Code</th>
            <th className="px-3 py-2 text-left font-medium text-slate-500">Particulars</th>
            {columns.map((col) => (
              <th key={col} className="px-3 py-2 text-right font-medium text-slate-500 whitespace-nowrap">
                {col}
              </th>
            ))}
          </tr>
        </thead>
        <tbody className="divide-y divide-slate-100 bg-white">
          {rows.length === 0 ? (
            <tr>
              <td colSpan={2 + columns.length} className="px-3 py-4 text-center text-slate-400">
                No entries
              </td>
            </tr>
          ) : (
            rows.map((row) => (
              <tr key={row.accountCode}>
                <td className="px-3 py-1.5 text-slate-500">{row.accountCode}</td>
                <td className="px-3 py-1.5 text-slate-800">{row.accountName}</td>
                {row.amounts.map((amt, i) => (
                  <td key={i} className="px-3 py-1.5 text-right tabular-nums text-slate-700">
                    {amt ? formatAmount(amt) : "—"}
                  </td>
                ))}
              </tr>
            ))
          )}
        </tbody>
        <tfoot className="bg-slate-50 font-semibold">
          <tr>
            <td colSpan={2} className="px-3 py-2 text-slate-800">Total</td>
            {totals.map((t, i) => (
              <td key={i} className="px-3 py-2 text-right tabular-nums text-slate-900">
                {formatAmount(t)}
              </td>
            ))}
          </tr>
        </tfoot>
      </table>
    </div>
  );
}

export default function DhanamConsolidationTable({ data }: { data: ConsolidationResponse }) {
  const hasLocationMeta = data.regionName || data.districtName || data.stateName;

  return (
    <div className="space-y-6">
      <div className="flex flex-col gap-1 text-sm text-slate-600 sm:flex-row sm:items-center sm:justify-between">
        <span>{data.message}</span>
        {hasLocationMeta && (
          <span className="text-slate-500">
            {[data.regionName, data.districtName, data.stateName].filter(Boolean).join(" · ")}
          </span>
        )}
      </div>
      <Section title="Receipts" columns={data.columns} rows={data.receiptRows} totals={data.receiptTotals} />
      <Section title="Payments" columns={data.columns} rows={data.paymentRows} totals={data.paymentTotals} />
    </div>
  );
}
