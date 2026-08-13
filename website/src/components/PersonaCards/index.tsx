import type {ReactNode} from 'react';
import clsx from 'clsx';
import Link from '@docusaurus/Link';
import Heading from '@theme/Heading';
import styles from './styles.module.css';

type PersonaItem = {
  title: string;
  description: string;
  to: string;
  linkLabel: string;
};

const Personas: PersonaItem[] = [
  {
    title: 'Use Stickies',
    description:
      "You have physical Stickies, but no firmware installed and no app set up yet. Flash firmware, attach Stickies to the body, connect to the companion app, and run a session.",
    to: '/docs/use/firmware-setup',
    linkLabel: 'Firmware Setup & Using the App',
  },
  {
    title: 'Get Stickies',
    description:
      'Get physical Stickies from scratch: PCB design and ordering assembled boards.',
    to: '/docs/get/pcb-electronics',
    linkLabel: 'Hardware & Build Guide',
  },
  {
    title: 'Develop Stickies',
    description:
      'Build your own software on top of the exposed BLE API, using the existing apps as reference implementations.',
    to: '/docs/develop/ble-api',
    linkLabel: 'BLE Services & Reference Apps',
  },
];

export default function PersonaCards(): ReactNode {
  return (
    <section className={styles.section}>
      <div className="container">
        <div className="row">
          {Personas.map((persona) => (
            <div key={persona.title} className={clsx('col col--4')}>
              <Link to={persona.to} className={styles.card}>
                <Heading as="h3" className={styles.cardTitle}>
                  {persona.title}
                </Heading>
                <p className={styles.cardDescription}>
                  {persona.description}
                </p>
                <span className={styles.cardLink}>{persona.linkLabel} →</span>
              </Link>
            </div>
          ))}
        </div>
      </div>
    </section>
  );
}
