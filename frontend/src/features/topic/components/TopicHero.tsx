import { Link } from "react-router";
import { Astronaut, CompanionTag } from "../../../components/art/Astronaut";
import { CollectionArt } from "../../../components/art/CollectionArt";
import { EvidenceBadge } from "../../../components/science/EvidenceBadge";
import { useFocusedHeading } from "../../../components/ui/useFocusedHeading";
import { Companion } from "../../../components/universe/Companion";
import { Words } from "../../../components/universe/Words";
import { EVIDENCE_LABEL_TEXT, RESEARCH_STATUS_TEXT } from "../../../lib/scientificLabels";
import { ExperienceLauncher } from "../../experience/components/ExperienceLauncher";
import { isSyntheticPlanet } from "../../experience/synthetic";
import { exploreHref } from "../../explore/url";
import { formatMeasurement, label } from "../format";
import type { TopicDetail } from "../types";

/** The longest value, in characters, that fits the margin. */
const MARGIN_LENGTH = 40;

/** Where the topic sits, its name, its labels and its hook. The same beside a planet and beside a drawing. */
function Introduction({ topic }: { topic: TopicDetail }) {
  const heading = useFocusedHeading(topic.slug);
  return <>
    <nav aria-label="Breadcrumb" className="world-aside caption relative z-10 flex flex-wrap items-center gap-x-2.5 text-mist">
      <Link to="/explore" className="inline-flex min-h-11 items-center hover:text-ice">Explore</Link><span aria-hidden="true">/</span>
      <Link to={exploreHref({ category: topic.category.slug, page: 1 })} className="inline-flex min-h-11 items-center hover:text-ice">{topic.category.name}</Link><span aria-hidden="true">/</span>
      <span aria-current="page" className="text-starlight normal-case">{topic.name}</span>
    </nav>
    <div className="relative z-10 mt-6 plate:mt-10 plate:max-w-[44%]">
      <h1 tabIndex={-1} ref={heading} className="display-page"><Words>{topic.name}</Words></h1>
      <div className="mt-6 flex flex-wrap items-center gap-2.5">
        <span className="chip min-h-8"><span className="sr-only">Evidence: </span><EvidenceBadge evidence={topic.evidenceLabel} /></span>
        {topic.researchStatus === "UNDER_INVESTIGATION" && <>
          <span className="chip min-h-8 text-mist">
            <svg width="12" height="12" viewBox="0 0 12 12" aria-hidden="true" fill="none" stroke="currentColor" strokeWidth="1.3">
              <circle cx="5" cy="5" r="3.5" /><path d="M7.6 7.6 11 11" />
            </svg>{RESEARCH_STATUS_TEXT.UNDER_INVESTIGATION}
          </span>
          {topic.researchStatusNote && <span className="text-sm text-mist">{topic.researchStatusNote}</span>}
        </>}
      </div>
      {topic.hook && <p className="world-aside mt-6 max-w-[33rem] text-lg leading-relaxed text-mist">{topic.hook}</p>}
    </div>
  </>;
}

/**
 * The topic's opening plate. The drawing belongs to the topic's collection, so its caption says that it is not
 * a picture of the topic. Up to three values stand in the margin, without lines to the drawing: a line would
 * claim a position nobody measured. Below 900px they are hidden, and a long one never stands there; the
 * measurements table has every value. Names and labels keep their letter case, which carries meaning in
 * astronomy: TRAPPIST-1e is a planet, and a capital letter would name a companion star.
 */
export function TopicHero({ topic }: { topic: TopicDetail }) {
  const values = topic.keyProperties.filter(p => formatMeasurement(p).length <= MARGIN_LENGTH).slice(0, 3);
  const facts = values.map(p => <div key={p.key} className="caption">
    <dt className="normal-case">{p.label}</dt>
    <dd className="mt-1 text-mist"><span className="normal-case">{formatMeasurement(p)}</span> · {label(p.valueKind)} · {EVIDENCE_LABEL_TEXT[p.evidenceLabel]} · <span className="normal-case">{p.reference.referenceLabel}</span></dd>
  </div>);
  // The planet is invented, so only a synthetic world may have it. A real one keeps the drawing, whatever its experience.
  if (topic.experience && isSyntheticPlanet(topic.experience)) return <header>
    <ExperienceLauncher experience={topic.experience} facts={values.length > 0 && <PlanetFacts values={values} />}
      companion={<Companion place="world" pose="drifting" />}>
      <Introduction topic={topic} />
    </ExperienceLauncher>
  </header>;
  return <header className="relative overflow-clip">
    <div className="page-layer max-plate:hidden">
      <div className="absolute top-[46%] right-[calc(max(14%,10rem)+1.5rem)] aspect-[4/3] w-[52%] -translate-y-1/2"><CollectionArt slug={topic.category.slug} /></div>
      <Astronaut pose="observing" className="absolute left-[45%] -bottom-7 w-[12.6%]" />
    </div>

    <div className="page-gutter relative pt-6 pb-8 plate:min-h-[40rem] plate:pb-28"><Introduction topic={topic} /></div>

    {/* Below 900px the drawing follows the text instead of standing beside it. */}
    <div className="relative mx-auto h-56 max-w-96 plate:hidden"><CollectionArt slug={topic.category.slug} /></div>
    {values.length > 0 && <div className="page-layer max-plate:hidden"><dl className="pointer-events-auto absolute inset-y-24 right-0 flex w-[14%] min-w-40 flex-col justify-between">{facts}</dl></div>}
    {/* Stacked and narrow beside the companion, so that the captions never run under the figure. */}
    <div className="page-gutter relative flex flex-wrap gap-2 pb-6 plate:absolute plate:inset-x-0 plate:bottom-0 plate:flex-col plate:items-start plate:*:max-w-[40%]">
      <p className="plate-tag"><span>Illustration · Not a picture of <span className="normal-case">{topic.name}</span></span></p>
      <CompanionTag />
    </div>
  </header>;
}

/**
 * Values on an instrument arc around the planet. The arc's ticks lead from the values to the arc and stop
 * there: a line to a place on the planet would claim a position nobody measured.
 */
function PlanetFacts({ values }: { values: TopicDetail["keyProperties"] }) {
  return <div className="world-facts">
    <svg aria-hidden="true" viewBox="-1.2 -1.2 2.4 2.4" className="world-arc" fill="none" stroke="currentColor">
      <path d="M0.7424 -0.8542 A1.13 1.13 0 0 1 0.7424 0.8542" vectorEffect="non-scaling-stroke" strokeWidth="1" />
    </svg>
    <dl>{values.map(p => <div key={p.key}>
      <dt className="text-sm text-mist">{p.label}</dt>
      <dd>
        <span data-lean className="block text-xl leading-snug font-light">{formatMeasurement(p)}</span>
        <span className="mt-1 block text-[13px] leading-snug text-mist">{label(p.valueKind)} · {EVIDENCE_LABEL_TEXT[p.evidenceLabel]}<br />{p.reference.referenceLabel}</span>
      </dd>
    </div>)}</dl>
  </div>;
}
