import { KeyRound } from 'lucide-react'

export interface RsaExercise {
    p: number
    q: number
    e: number
    message: number
}

export interface RsaAnswer {
    n: string
    phi: string
    d: string
    ciphertext: string
    recoveredMessage: string
}

interface Props {
    exercise: RsaExercise
    answer: RsaAnswer
    disabled: boolean
    onChange: (answer: RsaAnswer) => void
}

const fields: {
    key: keyof RsaAnswer
    label: string
    formula: string
}[] = [
    {
        key: 'n',
        label: 'RSA Modulus',
        formula: 'n = p × q',
    },
    {
        key: 'phi',
        label: "Euler's Totient",
        formula: 'φ(n) = (p − 1)(q − 1)',
    },
    {
        key: 'd',
        label: 'Private Exponent',
        formula: 'e × d ≡ 1 (mod φ(n))',
    },
    {
        key: 'ciphertext',
        label: 'Encrypted Integer',
        formula: 'c = m^e mod n',
    },
    {
        key: 'recoveredMessage',
        label: 'Recovered Integer',
        formula: 'm = c^d mod n',
    },
]

export function RSAWorkbench({
    exercise,
    answer,
    disabled,
    onChange,
}: Props) {
    return (
        <section className="tls-crypto-tool">
            <div className="tls-tool-heading">
                <KeyRound size={22} />
                <div>
                    <h3>RSA Mathematics</h3>
                    <p>Workbench 01 · Educational RSA</p>
                </div>
            </div>

            <div className="tls-crypto-grid">
                {[
                    ['Prime p', exercise.p],
                    ['Prime q', exercise.q],
                    ['Public exponent e', exercise.e],
                    ['Message m', exercise.message],
                ].map(([label, value]) => (
                    <div
                        className="tls-crypto-value"
                        key={label}
                    >
                        <small>{label}</small>
                        <strong>{value}</strong>
                    </div>
                ))}
            </div>

            <div className="tls-notice">
                Calculate the RSA parameters using the
                supplied small prime numbers. These
                parameters are for mathematics training
                and are not suitable for real security.
            </div>

            <fieldset disabled={disabled}>
                <legend>RSA Calculations</legend>

                <div className="tls-crypto-fields">
                    {fields.map(field => (
                        <label
                            className="tls-crypto-field"
                            key={field.key}
                        >
                            <strong>{field.label}</strong>

                            <code>{field.formula}</code>

                            <input
                                type="text"
                                inputMode="numeric"
                                maxLength={20}
                                placeholder="Enter result"
                                value={answer[field.key]}
                                onChange={event =>
                                    onChange({
                                        ...answer,
                                        [field.key]:
                                            event.target.value
                                                .replace(/\D/g, ''),
                                    })
                                }
                            />
                        </label>
                    ))}
                </div>
            </fieldset>
        </section>
    )
}
