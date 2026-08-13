import {type ReactNode, useEffect, useState} from 'react';
import {BODY_OUTLINE_PATHS} from './bodyOutlinePaths';
import {STICKY_CONFIGS} from './configs';
import styles from './styles.module.css';

const INTERVAL_MS = 2500;

function usePrefersReducedMotion(): boolean {
  const [reduced, setReduced] = useState(false);
  useEffect(() => {
    const query = window.matchMedia('(prefers-reduced-motion: reduce)');
    setReduced(query.matches);
    const onChange = () => setReduced(query.matches);
    query.addEventListener('change', onChange);
    return () => query.removeEventListener('change', onChange);
  }, []);
  return reduced;
}

export default function StickyConfigDiagram(): ReactNode {
  const [index, setIndex] = useState(0);
  const reducedMotion = usePrefersReducedMotion();

  useEffect(() => {
    if (reducedMotion) {
      return;
    }
    const timer = setInterval(() => {
      setIndex((i) => (i + 1) % STICKY_CONFIGS.length);
    }, INTERVAL_MS);
    return () => clearInterval(timer);
  }, [reducedMotion]);

  const config = STICKY_CONFIGS[index];
  const sensing = config.markers.filter((m) => m.type === 'sensing');
  const feedback = config.markers.filter((m) => m.type === 'feedback');

  return (
    <div className={styles.wrapper}>
      <svg viewBox="0 0 400 1000" className={styles.svg} role="img" aria-label={`Sticky placement for ${config.title}`}>
        <g
          fill="none"
          stroke="var(--ifm-font-color-base)"
          strokeWidth="4"
          strokeLinecap="round"
          strokeLinejoin="round">
          {BODY_OUTLINE_PATHS.map((d, i) => (
            <path key={i} d={d} />
          ))}
        </g>
        <g key={index} className={styles.markerGroup}>
          {config.markers.map((marker) => {
            const cx = marker.x * 400;
            const cy = marker.y * 1000;
            // Bandaid proportions match the app's own on-body marker
            // (BodySilhouette.kt drawStickyMarker): a white rounded rect
            // with a thin border, and a smaller colored square "pad"
            // centered inside it — not a solid color square.
            const outerWidth = 46;
            const outerHeight = 20;
            const padSize = 14;
            return (
              <g key={marker.label}>
                <rect
                  x={cx - outerWidth / 2}
                  y={cy - outerHeight / 2}
                  width={outerWidth}
                  height={outerHeight}
                  rx={6}
                  className={styles.markerOuter}
                />
                <rect
                  x={cx - padSize / 2}
                  y={cy - padSize / 2}
                  width={padSize}
                  height={padSize}
                  className={
                    marker.type === 'sensing' ? styles.sensing : styles.feedback
                  }
                />
              </g>
            );
          })}
        </g>
      </svg>

      <div className={styles.caption}>
        {/* Static labels — never re-key these, so they don't fade with
            the rest of the caption when the config changes, matching
            the body outline's permanence. */}
        <p className={styles.captionLabel}>Example training context</p>
        <p key={`title-${index}`} className={`${styles.captionTitle} ${styles.dynamicFade}`}>
          {config.title}
        </p>
        <div className={styles.captionGroups}>
          <div className={styles.captionGroup}>
            <p className={styles.captionGroupTitle}>Sensing</p>
            <div key={`sensing-${index}`} className={styles.dynamicFade}>
              {sensing.map((m) => (
                <p key={m.label} className={styles.captionLine}>
                  <span
                    className={styles.captionSwatch}
                    data-type="sensing"
                  />
                  {m.label}
                </p>
              ))}
            </div>
          </div>
          <div className={styles.captionGroup}>
            <p className={styles.captionGroupTitle}>Feedback</p>
            <div key={`feedback-${index}`} className={styles.dynamicFade}>
              {feedback.map((m) => (
                <p key={m.label} className={styles.captionLine}>
                  <span
                    className={styles.captionSwatch}
                    data-type="feedback"
                  />
                  {m.label}
                </p>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
