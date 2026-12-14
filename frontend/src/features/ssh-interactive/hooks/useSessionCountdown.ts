import { useEffect, useState } from 'react'

import type { SshSession } from '../sshInteractive.types'

export function useSessionCountdown(
    session: SshSession | null,
    synchronizedAt: number | null,
) {
    const [remainingMillis, setRemainingMillis] = useState(0)

    useEffect(() => {
        if (!session) {
            setRemainingMillis(0)
            return
        }

        const maximum = session.durationSeconds * 1000

        const initial = Math.max(
            0,
            Math.min(maximum, session.remainingMillis),
        )

        if (session.status !== 'RUNNING') {
            setRemainingMillis(
                session.status === 'CREATED' ||
                session.status === 'READY'
                    ? maximum
                    : 0,
            )

            return
        }

        const anchor = synchronizedAt ?? performance.now()

        function update() {
            const elapsed = Math.max(
                0,
                performance.now() - anchor,
            )

            setRemainingMillis(
                Math.max(0, initial - elapsed),
            )
        }

        update()

        const timer = setInterval(update, 250)

        return () => clearInterval(timer)
    }, [session, synchronizedAt])

    const totalSeconds = Math.ceil(remainingMillis / 1000)

    const minutes = Math.floor(totalSeconds / 60)

    const seconds = totalSeconds % 60

    const formatted =
        `${String(minutes).padStart(2, '0')}:` +
        `${String(seconds).padStart(2, '0')}`

    const durationMillis =
        (session?.durationSeconds ?? 0) * 1000

    const percentage = durationMillis > 0
        ? Math.min(
            100,
            Math.max(
                0,
                remainingMillis / durationMillis * 100,
            ),
        )
        : 0

    return {
        remainingMillis,
        totalSeconds,
        formatted,
        percentage,

        expired:
            session?.status === 'RUNNING' &&
            remainingMillis === 0,
    }
}
