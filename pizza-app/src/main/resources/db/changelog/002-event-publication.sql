-- liquibase formatted sql

-- changeset pizza:002-event-publication
-- Spring Modulith event publication registry (spring-modulith-events-jpa 2.2, entity EVENT_PUBLICATION)
CREATE TABLE event_publication
(
    id                     UUID                        NOT NULL,
    listener_id            VARCHAR(512)                NOT NULL,
    event_type             VARCHAR(512)                NOT NULL,
    serialized_event       VARCHAR(4000)               NOT NULL,
    publication_date       TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    completion_date        TIMESTAMP(6) WITH TIME ZONE,
    status                 VARCHAR(20),
    completion_attempts    INT                         NOT NULL,
    last_resubmission_date TIMESTAMP(6) WITH TIME ZONE,
    PRIMARY KEY (id)
);

CREATE INDEX event_publication_by_completion_date_idx ON event_publication (completion_date);
