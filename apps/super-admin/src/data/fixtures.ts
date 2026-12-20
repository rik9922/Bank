export const NAV_GROUPS = [
  'Overview',
  'Customers',
  'Institutions & Tenants',
  'Providers & Integrations',
  'API Management',
  'Product Catalogues',
  'Financial Operations',
  'Risk & Compliance',
  'Disputes & Support',
  'Reconciliation & Settlement',
  'Automation & Workflows',
  'Notifications & Communications',
  'Reports & Analytics',
  'Security & Access',
  'Platform Configuration',
  'Audit & Governance',
] as const;

export type NavGroup = (typeof NAV_GROUPS)[number];

export interface ProviderRow {
  providerId: string;
  category: string;
  business: string;
  technical: string;
  productionAuth: string;
  envHealth: string;
}

export const SIM_PROVIDERS: ProviderRow[] = [
  { providerId: 'sim-bank-alpha', category: 'BANK', business: 'APPROVED', technical: 'SANDBOX', productionAuth: 'NOT_REQUESTED', envHealth: 'HEALTHY' },
  { providerId: 'sim-bank-beta', category: 'BANK', business: 'APPROVED', technical: 'SANDBOX', productionAuth: 'NOT_REQUESTED', envHealth: 'HEALTHY' },
  { providerId: 'sim-upi-psp', category: 'UPI_ECOSYSTEM', business: 'DUE_DILIGENCE', technical: 'SANDBOX', productionAuth: 'NOT_REQUESTED', envHealth: 'DEGRADED' },
  { providerId: 'sim-telecom-airtel-style', category: 'TELECOM', business: 'APPROVED', technical: 'SANDBOX', productionAuth: 'NOT_REQUESTED', envHealth: 'HEALTHY' },
  { providerId: 'sim-biller-bbps-style', category: 'BBPS_ECOSYSTEM', business: 'DUE_DILIGENCE', technical: 'SANDBOX', productionAuth: 'NOT_REQUESTED', envHealth: 'HEALTHY' },
  { providerId: 'sim-card-issuer', category: 'CARD_ECOSYSTEM', business: 'PROSPECT', technical: 'SANDBOX', productionAuth: 'NOT_REQUESTED', envHealth: 'UNKNOWN' },
  { providerId: 'sim-nbfc-lender', category: 'LENDING', business: 'CONTRACT_REVIEW', technical: 'SANDBOX', productionAuth: 'NOT_REQUESTED', envHealth: 'HEALTHY' },
];

export interface PaymentOpsRow {
  paymentId: string;
  utr: string;
  providerId: string;
  amountInr: string;
  rawStatus: string;
  normalisedStatus: 'UNKNOWN' | 'PENDING' | 'SUCCESS' | 'FAILED';
  ageLabel: string;
}

export const SIM_PAYMENTS: PaymentOpsRow[] = [
  { paymentId: 'tx_sim_01', utr: 'SIMUTR20261220001', providerId: 'sim-upi-psp', amountInr: '₹500.00', rawStatus: 'HTTP_TIMEOUT_AFTER_SUBMIT', normalisedStatus: 'UNKNOWN', ageLabel: '18m' },
  { paymentId: 'tx_sim_03', utr: 'SIMBIL20261219088', providerId: 'sim-biller-bbps-style', amountInr: '₹1,480.50', rawStatus: 'ACK_200_PROCESSING', normalisedStatus: 'PENDING', ageLabel: '21h' },
  { paymentId: 'tx_sim_02', utr: 'SIMRCH20261220042', providerId: 'sim-telecom-airtel-style', amountInr: '₹299.00', rawStatus: 'FULFILLED', normalisedStatus: 'SUCCESS', ageLabel: '3h' },
  { paymentId: 'tx_sim_05', utr: 'N/A', providerId: 'sim-bank-alpha', amountInr: '₹2,000.00', rawStatus: 'PRE_SUBMIT_COOLING', normalisedStatus: 'FAILED', ageLabel: '3d' },
];

export const SIM_CATALOGUE_PLANS = [
  { id: 'SIM_PRE_299', operator: 'SIM_OP_A', circle: 'DL', price: '₹299.00', validity: '28 days', sourceVersion: 'sim-v1', status: 'PUBLISHED (LKG)' },
  { id: 'SIM_PRE_719', operator: 'SIM_OP_A', circle: 'MH', price: '₹719.00', validity: '84 days', sourceVersion: 'sim-v1', status: 'PUBLISHED (LKG)' },
];

export const SIM_APPROVALS = [
  { id: 'apr_sim_01', initiator: 'usr_sim_admin_001', action: 'CAPABILITY_PROD_ACTIVATE', resource: 'sim-bank-alpha', status: 'PENDING_SECOND_APPROVAL' },
];
