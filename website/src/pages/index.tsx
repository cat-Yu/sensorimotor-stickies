import {type ReactNode, useEffect, useRef, useState} from 'react';
import clsx from 'clsx';
import Link from '@docusaurus/Link';
import useBaseUrl from '@docusaurus/useBaseUrl';
import useDocusaurusContext from '@docusaurus/useDocusaurusContext';
import Layout from '@theme/Layout';
import HomepageFeatures from '@site/src/components/HomepageFeatures';
import PersonaCards from '@site/src/components/PersonaCards';
import StickyConfigDiagram from '@site/src/components/StickyConfigDiagram';
import Heading from '@theme/Heading';

import styles from './index.module.css';

const KIT_INTEREST_FORM_URL =
  'https://docs.google.com/forms/d/e/1FAIpQLSdqPqao0Dn8-cye1MPYA8BkuK-Y1x6SPdYD5sxZnrJTTeSSXg/viewform';
const FEATURE_REQUEST_URL =
  'https://github.com/cat-Yu/sensorimotor-stickies/issues/new';

function HomepageHeader() {
  const {siteConfig} = useDocusaurusContext();
  const logoSrc = useBaseUrl('img/thumbnail-hero.png');
  const textBlockRef = useRef<HTMLDivElement>(null);
  // Flexbox's align-items: stretch doesn't apply to replaced elements
  // (img) with an intrinsic aspect ratio, and combining aspect-ratio with
  // stretch on a wrapper div hit further indefinite-size edge cases in
  // testing — neither reliably matched the icon's size to its sibling.
  // Measuring the actual rendered height directly sidesteps all of that.
  const [iconSize, setIconSize] = useState<number | null>(null);

  useEffect(() => {
    const el = textBlockRef.current;
    if (!el) {
      return;
    }
    const observer = new ResizeObserver((entries) => {
      for (const entry of entries) {
        setIconSize(entry.contentRect.height);
      }
    });
    observer.observe(el);
    return () => observer.disconnect();
  }, []);

  return (
    <header className={clsx('hero', styles.heroBanner)}>
      <div className={clsx('container', styles.heroInner)}>
        <div className={styles.heroIllustration}>
          <StickyConfigDiagram />
        </div>
        <div className={styles.heroText}>
          <div className={styles.heroTitleRow}>
            <div
              className={styles.heroTitleIconWrap}
              style={
                iconSize
                  ? {width: iconSize, height: iconSize}
                  : {width: 100, height: 100}
              }>
              <img src={logoSrc} alt="" className={styles.heroTitleIcon} />
            </div>
            <div className={styles.heroTitleTextBlock} ref={textBlockRef}>
              <Heading
                as="h1"
                className={clsx('hero__title', styles.heroTitleText)}>
                {siteConfig.title}
              </Heading>
              <p className="hero__subtitle">{siteConfig.tagline}</p>
            </div>
          </div>
          <HomepageFeatures />
        </div>
      </div>
    </header>
  );
}

function KitInterestBanner() {
  return (
    <section className={styles.kitBanner}>
      <div className={clsx('container', styles.kitBannerInner)}>
        <div className={styles.ctaGroup}>
          <p className={styles.kitBannerText}>
            Interested in receiving a research kit?
          </p>
          <Link className="button button--primary" to={KIT_INTEREST_FORM_URL}>
            Request a Kit
          </Link>
        </div>
        <div className={styles.ctaGroup}>
          <p className={styles.kitBannerText}>Feature requests?</p>
          <Link className="button button--primary" to={FEATURE_REQUEST_URL}>
            Let Us Know
          </Link>
        </div>
      </div>
    </section>
  );
}

function BottomLinks() {
  return (
    <section className={styles.bottomLinks}>
      <div className={clsx('container', styles.bottomLinksInner)}>
        <Link
          className="button button--secondary button--outline button--lg"
          to="/docs/publications">
          Publications
        </Link>
        <Link
          className="button button--secondary button--outline button--lg"
          to="/docs/contributors">
          Contributors
        </Link>
      </div>
    </section>
  );
}

export default function Home(): ReactNode {
  const {siteConfig} = useDocusaurusContext();
  return (
    <Layout
      title={siteConfig.title}
      description="An open-source, reconfigurable on-body platform for closed-loop sensorimotor training.">
      <HomepageHeader />
      <main>
        <KitInterestBanner />
        <PersonaCards />
        <BottomLinks />
      </main>
    </Layout>
  );
}
