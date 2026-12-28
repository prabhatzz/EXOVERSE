import { EvidenceBadge } from "../../../components/science/EvidenceBadge";
import { formatUncertainty, formatValue, label } from "../format";
import type { KeyProperty } from "../types";
import { SourceLink } from "./SourceLink";

const COLUMNS = ["Quantity", "Value", "Uncertainty", "Unit", "Value kind", "Evidence", "Source"];

/**
 * Every value with its uncertainty, unit, kind, evidence label and source, as the API gives them: the page
 * computes and labels nothing. On a narrow screen the table scrolls inside its own frame, never the page.
 */
export function Measurements({ properties }: { properties: KeyProperty[] }) {
  if (!properties.length) return null;
  return <section aria-labelledby="measurements-title" className="page-section unfolds">
    <p id="measurements-title" className="eyebrow">Measurements</p>
    <h2 className="display-part mt-4">The numbers, and how well they are known.</h2>
    {/* Focusable, so that the keyboard can scroll it too. */}
    <div className="glass mt-6 overflow-clip"><div role="group" aria-labelledby="measurements-title" tabIndex={0} className="relative overflow-x-auto rounded-[inherit]">
      <table className="w-full min-w-[56rem] text-left text-sm wrap-normal">
        <thead className="caption text-mist"><tr>
          {COLUMNS.map(name => <th key={name} scope="col" className={`px-4 py-3.5 font-normal ${name === "Value" || name === "Uncertainty" ? "text-right" : ""}`}>{name}</th>)}
        </tr></thead>
        <tbody>{properties.map(p => {
          const uncertainty = formatUncertainty(p.uncertainty);
          return <tr key={p.key} className="border-t border-line align-baseline *:px-4 *:py-4">
            <th scope="row" className="font-normal">{p.label}
              <span className="caption block text-dim">{p.measurementCount} {p.measurementCount === 1 ? "measurement" : "measurements"}</span>
            </th>
            <td className="text-right font-mono tabular-nums">{formatValue(p)}</td>
            <td className="text-right font-mono whitespace-nowrap text-mist tabular-nums">{uncertainty || <span className="text-dim">None stored</span>}</td>
            <td className="font-mono text-mist">{p.unit ?? <span className="text-dim">None</span>}</td>
            <td className="caption text-mist">{label(p.valueKind)}</td>
            <td className="caption text-mist"><EvidenceBadge evidence={p.evidenceLabel} /></td>
            <td className="text-mist"><SourceLink source={p.reference} />
              {p.reference.publishedOn && <> · <time dateTime={p.reference.publishedOn}>{p.reference.publishedOn}</time></>}
            </td>
          </tr>;
        })}</tbody>
      </table>
    </div></div>
  </section>;
}
