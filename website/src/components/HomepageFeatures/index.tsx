import type {ReactNode} from 'react';
import Heading from '@theme/Heading';
import styles from './styles.module.css';

type FeatureItem = {
  title: string;
  color: string;
  description: ReactNode;
};

const FeatureList: FeatureItem[] = [
  {
    title: 'Reconfigurable',
    color: 'var(--sm-pink)',
    description: (
      <>
        The same hardware and firmware are reconfigured across tasks,
        users, and training goals through a body-centered configuration
        model — no task-specific firmware rewrites.
      </>
    ),
  },
  {
    title: 'Sensing Stickies',
    color: 'var(--sm-orange)',
    description: (
      <>
        A 6-axis inertial measurement unit (IMU), and an optional tactile
        sensing extension patch, from wherever they're placed on the body.
      </>
    ),
  },
  {
    title: 'Feedback Stickies',
    color: 'var(--sm-blue)',
    description: (
      <>
        One or two vibrotactile motors deliver localized, on-body cues in
        real-time, without competing for visual or auditory attention.
      </>
    ),
  },
];

function Feature({title, color, description}: FeatureItem) {
  return (
    <div className={styles.feature}>
      <div className={styles.featureSwatch} style={{background: color}} />
      <div>
        <Heading as="h3" className={styles.featureTitle}>
          {title}
        </Heading>
        <p className={styles.featureDescription}>{description}</p>
      </div>
    </div>
  );
}

export default function HomepageFeatures(): ReactNode {
  return (
    <div className={styles.features}>
      {FeatureList.map((props, idx) => (
        <Feature key={idx} {...props} />
      ))}
    </div>
  );
}
