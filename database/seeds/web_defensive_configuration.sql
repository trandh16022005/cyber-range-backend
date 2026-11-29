BEGIN;
SET LOCAL search_path TO public, pg_catalog;
SELECT pg_advisory_xact_lock(84120723);
DO $seed$
DECLARE
    scenario_key BIGINT;
    task_key BIGINT;
    row_config RECORD;
    rubric RECORD;
    range_key BIGINT;
    asset_key BIGINT;
BEGIN
    IF NOT EXISTS (SELECT FROM scenarios WHERE lower(name) = 'web attack scenario') THEN
        INSERT INTO scenarios(name,description,type,difficulty,status)
        VALUES ('Web Attack Scenario','Điều tra Access Log và Application Log trong mạng Web cô lập. Đối chiếu các Event, xác định ứng dụng và viết báo cáo có Evidence.','WEB_ATTACK','INTERMEDIATE','PUBLISHED');
    END IF;
    SELECT id INTO STRICT scenario_key FROM scenarios WHERE lower(name) = 'web attack scenario';
    IF NOT EXISTS (SELECT FROM scenarios WHERE id=scenario_key AND type='WEB_ATTACK' AND status='PUBLISHED' AND name='Web Attack Scenario') THEN
        RAISE EXCEPTION 'Existing Web Scenario conflicts with Web V1';
    END IF;
    FOR row_config IN SELECT * FROM (VALUES
        (1,'Monitor Web Activity','Quan sát hai nguồn log và ghi nhận các Event liên quan.','MONITOR',0),
        (2,'Detect Web Attack','Chọn tập Event, phân loại hoạt động và giải thích kết luận.','DETECT',15),
        (3,'Identify the Affected Application or Asset','Đối chiếu ứng dụng hoặc asset với các bản ghi.','IDENTIFY',0),
        (4,'Submit an Incident Report','Lập timeline, nêu kết luận và khuyến nghị dựa trên Evidence.','REPORT',10)
    ) t(seq,name,description,kind,maximum)
    LOOP
        INSERT INTO defensive_tasks(scenario_id,name,description,task_type,sequence_order,max_score)
        VALUES(scenario_key,row_config.name,row_config.description,row_config.kind,row_config.seq,row_config.maximum)
        ON CONFLICT(scenario_id,sequence_order) DO NOTHING;
        SELECT id INTO STRICT task_key FROM defensive_tasks WHERE scenario_id=scenario_key AND sequence_order=row_config.seq
            AND name=row_config.name AND max_score=row_config.maximum AND task_type=row_config.kind AND required;
        FOR rubric IN SELECT * FROM (VALUES
            (1,'Log observations',0,'AUTOMATIC','{"ruleType":"EVIDENCE_FIELD_MATCH","evidenceType":"WEB_INVESTIGATION","conditions":{"hasObservations":true},"score":0}'::jsonb),
            (2,'Relevant events',10,'AUTOMATIC','{"ruleType":"SET_MATCH","evidenceType":"WEB_INVESTIGATION","selectedField":"selected","referenceField":"reference","score":10}'::jsonb),
            (2,'Classification and affected application',5,'AUTOMATIC','{"ruleType":"EVIDENCE_FIELD_MATCH","evidenceType":"WEB_INVESTIGATION","conditions":{"classificationCorrect":true,"assetCorrect":true},"score":5}'::jsonb),
            (3,'Asset identification',0,'AUTOMATIC','{"ruleType":"EVIDENCE_FIELD_MATCH","evidenceType":"WEB_INVESTIGATION","conditions":{"assetCorrect":true},"score":0}'::jsonb),
            (4,'Incident report quality',10,'MANUAL',NULL::jsonb)
        ) c(seq,name,maximum,kind,rule) WHERE seq=row_config.seq
        LOOP
            IF NOT EXISTS (SELECT FROM assessment_criteria WHERE defensive_task_id=task_key AND name=rubric.name) THEN
                INSERT INTO assessment_criteria(defensive_task_id,name,max_score,criterion_type,scoring_rule)
                VALUES(task_key,rubric.name,rubric.maximum,rubric.kind,rubric.rule);
            END IF;
            IF (SELECT count(*) FROM assessment_criteria WHERE defensive_task_id=task_key AND name=rubric.name
                AND max_score=rubric.maximum AND criterion_type=rubric.kind AND scoring_rule IS NOT DISTINCT FROM rubric.rule) <> 1 THEN
                RAISE EXCEPTION 'Web rubric conflict for %',rubric.name;
            END IF;
        END LOOP;
        IF (SELECT count(*) FROM assessment_criteria WHERE defensive_task_id=task_key) <> (CASE WHEN row_config.seq=2 THEN 2 ELSE 1 END) THEN
            RAISE EXCEPTION 'Unexpected Web criteria for %',row_config.name;
        END IF;
    END LOOP;
    IF (SELECT count(*) FROM defensive_tasks WHERE scenario_id=scenario_key) <> 4 THEN
        RAISE EXCEPTION 'Unexpected Web tasks';
    END IF;
    IF NOT EXISTS (SELECT FROM cyber_ranges WHERE name='Web Training Range') THEN
        INSERT INTO cyber_ranges(name,description,environment_type,status) VALUES
        ('Web Training Range','Mạng nội bộ của phiên thực hành Web','DOCKER','ACTIVE');
    END IF;
    SELECT id INTO STRICT range_key FROM cyber_ranges WHERE name='Web Training Range' AND status='ACTIVE';
    IF NOT EXISTS (SELECT FROM assets WHERE cyber_range_id=range_key AND hostname='training-web') THEN
        INSERT INTO assets(cyber_range_id,name,asset_type,hostname,status) VALUES(range_key,'Training Portal','WEB_SERVER','training-web','OFFLINE');
    END IF;
    SELECT id INTO STRICT asset_key FROM assets WHERE cyber_range_id=range_key AND hostname='training-web';
    IF NOT EXISTS (SELECT FROM services WHERE asset_id=asset_key AND service_type='HTTP') THEN
        INSERT INTO services(asset_id,name,service_type,port,protocol,status) VALUES(asset_key,'Training HTTP','HTTP',8080,'TCP','STOPPED');
    END IF;
    PERFORM id FROM services WHERE asset_id=asset_key AND service_type='HTTP' AND port=8080;
    IF NOT FOUND THEN RAISE EXCEPTION 'Conflicting HTTP service'; END IF;
END
$seed$;
COMMIT;
