import { ShieldCheck } from 'lucide-react'

import type { PolicyAnswer } from '../tlsvault.types'

export type SecurityControls =
    Omit<PolicyAnswer, 'certificateId'>

interface Props {
    controls: SecurityControls
    disabled: boolean
    onChange: (controls: SecurityControls) => void
}

const policies: {
    key: keyof SecurityControls
    title: string
    description: string
}[] = [
    {
        key: 'enforceHttps',
        title: 'Enforce HTTPS',
        description:
            'Require encrypted HTTP communication.',
    },
    {
        key: 'enableHsts',
        title: 'Enable HSTS',
        description:
            'Require browsers to use HTTPS for the configured host.',
    },
    {
        key: 'requireTls13',
        title: 'Require TLS 1.3',
        description:
            'Apply the TLS 1.3-only requirement of this training scenario.',
    },
    {
        key: 'disableLegacyRsaTransport',
        title: 'Disable Legacy RSA Key Transport',
        description:
            'Exclude legacy RSA key transport while allowing supported signature algorithms.',
    },
    {
        key: 'validateCertificateChain',
        title: 'Validate Certificate Chain',
        description:
            'Require certificate validation against trusted authorities.',
    },
    {
        key: 'verifyHostname',
        title: 'Verify Hostname',
        description:
            'Ensure the certificate identifies the intended service.',
    },
]

export function SecurityPolicyPanel({
    controls,
    disabled,
    onChange,
}: Props) {
    const enabled = policies.filter(
        policy => controls[policy.key],
    ).length

    return (
        <section className="tls-crypto-tool">
            <div className="tls-tool-heading">
                <ShieldCheck size={22} />
                <div>
                    <h3>Security Policy Configuration</h3>
                    <p>Workbench 02 · Secure Communication</p>
                </div>
            </div>

            <div className="tls-notice">
                Configure the communication policy for
                the fictional NovaTrust Financial environment.
                These controls represent a training assessment
                and do not modify real network services.
            </div>

            <fieldset disabled={disabled}>
                <legend>Security Controls</legend>

                <div className="tls-policy-list">
                    {policies.map(policy => (
                        <label
                            key={policy.key}
                            className={
                                'tls-policy-option' +
                                (controls[policy.key]
                                    ? ' is-enabled'
                                    : '')
                            }
                        >
                            <input
                                type="checkbox"
                                checked={controls[policy.key]}
                                onChange={event =>
                                    onChange({
                                        ...controls,
                                        [policy.key]:
                                            event.target.checked,
                                    })
                                }
                            />

                            <div>
                                <strong>{policy.title}</strong>
                                <p>{policy.description}</p>
                            </div>
                        </label>
                    ))}
                </div>
            </fieldset>

            <div className="tls-policy-progress">
                <span>Policy controls selected</span>
                <strong>{enabled} / 6</strong>
            </div>

            <div
                className="tls-progress"
                role="progressbar"
                aria-label="Selected security controls"
                aria-valuemin={0}
                aria-valuemax={6}
                aria-valuenow={enabled}
            >
                <div
                    style={{
                        width: `${enabled / 6 * 100}%`,
                    }}
                />
            </div>

            <p className="tls-policy-footnote">
                TLS 1.2 can also be secure when correctly
                configured. TLS 1.3-only is a requirement
                of this particular educational scenario.
            </p>
        </section>
    )
}
