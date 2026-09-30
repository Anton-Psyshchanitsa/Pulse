DO $$
BEGIN
    IF to_regclass('public.events') IS NOT NULL THEN
        ALTER TABLE public.events
            ADD COLUMN IF NOT EXISTS source_event_id VARCHAR(200);

        UPDATE public.events
        SET source_event_id = 'legacy-' || id::text
        WHERE source_event_id IS NULL OR btrim(source_event_id) = '';

        ALTER TABLE public.events
            ALTER COLUMN source_event_id SET NOT NULL;

        IF NOT EXISTS (
            SELECT 1
            FROM pg_constraint
            WHERE conname = 'uk_events_source_event'
              AND conrelid = to_regclass('public.events')
        ) THEN
            ALTER TABLE public.events
                ADD CONSTRAINT uk_events_source_event UNIQUE (source, source_event_id);
        END IF;
    END IF;
END $$;