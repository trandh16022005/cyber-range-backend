BEGIN;

CREATE TABLE public.competition_missions (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    scenario_id BIGINT NOT NULL REFERENCES public.scenarios(id),
    mission_code VARCHAR(20) NOT NULL,
    side VARCHAR(10) NOT NULL CHECK (side IN ('RED','BLUE')),
    title VARCHAR(150) NOT NULL,
    phase INTEGER NOT NULL CHECK (phase BETWEEN 1 AND 6),
    sequence_order INTEGER NOT NULL CHECK (sequence_order > 0),
    rule_code VARCHAR(80) NOT NULL,
    briefing TEXT NOT NULL,
    required_task TEXT NOT NULL,
    dataset_type VARCHAR(50) NOT NULL,
    points INTEGER NOT NULL CHECK (points > 0),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (scenario_id, mission_code),
    UNIQUE (scenario_id, side, sequence_order)
);

CREATE TABLE public.competition_mission_dependencies (
    mission_id BIGINT NOT NULL
        REFERENCES public.competition_missions(id),
    prerequisite_id BIGINT NOT NULL
        REFERENCES public.competition_missions(id),
    PRIMARY KEY (mission_id, prerequisite_id),
    CHECK (mission_id <> prerequisite_id)
);

CREATE TABLE public.match_missions (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    match_id BIGINT NOT NULL REFERENCES public.matches(id),
    mission_id BIGINT NOT NULL
        REFERENCES public.competition_missions(id),
    mission_code VARCHAR(20) NOT NULL,
    side VARCHAR(10) NOT NULL
        CHECK (side IN ('RED','BLUE')),
    definition JSONB NOT NULL
        CHECK (jsonb_typeof(definition) = 'object'),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (match_id, mission_id),
    UNIQUE (match_id, mission_code)
);

CREATE TABLE public.match_mission_progress (
    match_mission_id BIGINT PRIMARY KEY
        REFERENCES public.match_missions(id),
    status VARCHAR(20) NOT NULL DEFAULT 'LOCKED'
        CHECK (status IN (
            'LOCKED',
            'AVAILABLE',
            'IN_PROGRESS',
            'SUBMITTED',
            'COMPLETED'
        )),
    started_at TIMESTAMPTZ,
    completed_at TIMESTAMPTZ,
    revision BIGINT NOT NULL DEFAULT 0
        CHECK (revision >= 0),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE public.match_mission_datasets (
    match_mission_id BIGINT PRIMARY KEY
        REFERENCES public.match_missions(id),
    dataset JSONB NOT NULL
        CHECK (jsonb_typeof(dataset) = 'object'),
    validation_data JSONB NOT NULL
        CHECK (jsonb_typeof(validation_data) = 'object'),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE public.match_mission_attempts (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    match_mission_id BIGINT NOT NULL
        REFERENCES public.match_missions(id),
    submitted_by BIGINT NOT NULL
        REFERENCES public.users(id),
    answer JSONB NOT NULL
        CHECK (jsonb_typeof(answer) = 'object'),
    validation_result JSONB,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN (
            'PENDING',
            'VALIDATED',
            'REJECTED',
            'APPROVED'
        )),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_match_missions_match_side
    ON public.match_missions(match_id, side);

CREATE INDEX idx_mission_attempts_mission
    ON public.match_mission_attempts(match_mission_id);

CREATE UNIQUE INDEX uq_mission_approved_attempt
    ON public.match_mission_attempts(match_mission_id)
    WHERE status = 'APPROVED';

INSERT INTO public.competition_missions (
    scenario_id, mission_code, side, title,
    phase, sequence_order, rule_code,
    briefing, required_task, dataset_type, points
)
VALUES
(7,'R01','RED','Enterprise Asset Inventory',
1,1,'RED_OBJECTIVE_COMPLETED',
'Review the simulated enterprise asset inventory.',
'Classify assets by business importance.',
'ASSET_INVENTORY',50),

(7,'R02','RED','Security Baseline Assessment',
1,2,'RED_OBJECTIVE_COMPLETED',
'Review approved enterprise security policies.',
'Compare simulated records against the baseline.',
'SECURITY_BASELINE',50),

(7,'R03','RED','Authentication Risk Analysis',
2,3,'RED_OBJECTIVE_COMPLETED',
'Review synthetic authentication records.',
'Identify anomalies and document risk.',
'AUTHENTICATION_RECORDS',50),

(7,'R04','RED','Identity Risk Assessment',
3,4,'RED_CHALLENGE_COMPLETED',
'Review simulated identity security alerts.',
'Classify account-related risks.',
'IDENTITY_ALERTS',75),

(7,'R05','RED','Account Policy Review',
3,5,'RED_OBJECTIVE_COMPLETED',
'Review fictional account policy records.',
'Identify policy discrepancies.',
'ACCOUNT_POLICY',50),

(7,'R06','RED','Configuration Integrity Assessment',
4,6,'RED_CHALLENGE_COMPLETED',
'Review simulated configuration changes.',
'Identify deviations from approved records.',
'CONFIGURATION_RECORDS',75),

(7,'R07','RED','Security Control Evaluation',
4,7,'RED_OBJECTIVE_COMPLETED',
'Review enterprise security control records.',
'Evaluate control effectiveness.',
'CONTROL_RECORDS',50),

(7,'R08','RED','Business Impact Assessment',
5,8,'RED_CHALLENGE_COMPLETED',
'Review simulated service disruption.',
'Classify business impact.',
'SERVICE_IMPACT',75),

(7,'R09','RED','Enterprise Risk Correlation',
5,9,'RED_MISSION_COMPLETED',
'Review correlated fictional incident records.',
'Associate findings with business risks.',
'CORRELATION_RECORDS',100),

(7,'R10','RED','Security Remediation Review',
5,10,'RED_MISSION_COMPLETED',
'Review proposed defensive improvements.',
'Evaluate remediation priorities.',
'REMEDIATION_RECORDS',100),

(7,'R11','RED','Final Security Assessment Report',
6,11,'RED_FINAL_OBJECTIVE',
'Consolidate simulated assessment findings.',
'Prepare the final security assessment.',
'FINAL_ASSESSMENT',150),

(7,'B01','BLUE','Authentication Anomaly Detection',
2,1,'BLUE_INCIDENT_DETECTED',
'Monitor synthetic authentication records.',
'Identify abnormal authentication activity.',
'AUTHENTICATION_RECORDS',50),

(7,'B02','BLUE','Authentication Incident Analysis',
2,2,'BLUE_INCIDENT_ANALYZED',
'Investigate simulated authentication alerts.',
'Correlate evidence and classify severity.',
'AUTHENTICATION_RECORDS',75),

(7,'B03','BLUE','Suspicious Identity Detection',
3,3,'BLUE_INCIDENT_DETECTED',
'Monitor fictional identity security records.',
'Identify suspicious account activity.',
'IDENTITY_ALERTS',50),

(7,'B04','BLUE','Identity Incident Investigation',
3,4,'BLUE_INCIDENT_ANALYZED',
'Investigate simulated identity alerts.',
'Correlate related account records.',
'IDENTITY_ALERTS',75),

(7,'B05','BLUE','Identity Incident Containment',
3,5,'BLUE_INCIDENT_CONTAINED',
'Review simulated account protection options.',
'Select an appropriate defensive response.',
'IDENTITY_RESPONSE',100),

(7,'B06','BLUE','Configuration Drift Detection',
4,6,'BLUE_INCIDENT_DETECTED',
'Monitor approved configuration records.',
'Identify configuration discrepancies.',
'CONFIGURATION_RECORDS',50),

(7,'B07','BLUE','Configuration Incident Analysis',
4,7,'BLUE_INCIDENT_ANALYZED',
'Investigate simulated configuration alerts.',
'Assess severity and affected assets.',
'CONFIGURATION_RECORDS',75),

(7,'B08','BLUE','Configuration Risk Containment',
4,8,'BLUE_INCIDENT_CONTAINED',
'Review simulated configuration remediation.',
'Select an appropriate protective response.',
'CONFIGURATION_RESPONSE',100),

(7,'B09','BLUE','Service Continuity Recovery',
5,9,'BLUE_SERVICE_RECOVERED',
'Review simulated service health records.',
'Select and validate a recovery plan.',
'SERVICE_RECOVERY',100),

(7,'B10','BLUE','Final Incident Response Report',
6,10,'BLUE_FINAL_OBJECTIVE',
'Consolidate incident investigation findings.',
'Prepare the final incident response report.',
'FINAL_INCIDENT_REPORT',150);

INSERT INTO public.competition_mission_dependencies (
    mission_id, prerequisite_id
)
SELECT current_mission.id, previous_mission.id
FROM public.competition_missions current_mission
JOIN public.competition_missions previous_mission
    ON previous_mission.scenario_id =
       current_mission.scenario_id
    AND previous_mission.side = current_mission.side
    AND previous_mission.sequence_order =
        current_mission.sequence_order - 1
WHERE current_mission.scenario_id = 7;

COMMIT;

SELECT
    side,
    COUNT(*) AS missions,
    SUM(points) AS scoring_budget
FROM public.competition_missions
WHERE scenario_id = 7
GROUP BY side
ORDER BY side;