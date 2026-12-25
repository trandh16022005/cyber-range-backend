import {
    FileCheck2,
    CheckCircle2,
    XCircle,
} from 'lucide-react'

export interface CertificateRecord {
    id: string
    hostname: string
    trustedIssuer: boolean
    withinValidity: boolean
    hostnameMatches: boolean
}

interface Props {
    certificates: CertificateRecord[]
    selectedId: string
    disabled: boolean
    onSelect: (id: string) => void
}

function CertificateCheck({
    label,
    valid,
}: {
    label: string
    valid: boolean
}) {
    const Icon = valid ? CheckCircle2 : XCircle

    return (
        <div
            className={
                'tls-certificate-check ' +
                (valid ? 'is-valid' : 'is-invalid')
            }
        >
            <Icon size={17} />
            <span>{label}</span>
            <strong>
                {valid ? 'PASS' : 'FAIL'}
            </strong>
        </div>
    )
}

export function CertificateInspector({
    certificates,
    selectedId,
    disabled,
    onSelect,
}: Props) {
    return (
        <section className="tls-crypto-tool">
            <div className="tls-tool-heading">
                <FileCheck2 size={22} />
                <div>
                    <h3>Certificate Inspector</h3>
                    <p>Workbench 01 · Certificate Trust</p>
                </div>
            </div>

            <div className="tls-notice">
                Inspect the simulated certificate records.
                Select a certificate that satisfies issuer
                trust, validity and hostname verification.
            </div>

            <div
                className="tls-certificate-grid"
                role="radiogroup"
                aria-label="Select a certificate"
            >
                {certificates.map(certificate => (
                    <label
                        key={certificate.id}
                        className={
                            'tls-certificate-card' +
                            (selectedId === certificate.id
                                ? ' is-selected'
                                : '')
                        }
                    >
                        <div className="tls-certificate-header">
                            <input
                                type="radio"
                                name="tls-certificate"
                                disabled={disabled}
                                checked={
                                    selectedId === certificate.id
                                }
                                onChange={() =>
                                    onSelect(certificate.id)
                                }
                            />

                            <div>
                                <strong>
                                    {certificate.id}
                                </strong>
                                <small>
                                    {certificate.hostname}
                                </small>
                            </div>
                        </div>

                        <div className="tls-divider" />

                        <CertificateCheck
                            label="Trusted Issuer"
                            valid={certificate.trustedIssuer}
                        />

                        <CertificateCheck
                            label="Within Validity Period"
                            valid={certificate.withinValidity}
                        />

                        <CertificateCheck
                            label="Hostname Verification"
                            valid={certificate.hostnameMatches}
                        />
                    </label>
                ))}
            </div>

            <p className="tls-policy-footnote">
                These are synthetic certificate summaries,
                not live X.509 certificates or external
                certificate-chain verification results.
            </p>
        </section>
    )
}
