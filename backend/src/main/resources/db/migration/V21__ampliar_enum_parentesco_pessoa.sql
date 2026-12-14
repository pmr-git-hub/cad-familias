-- V21__ampliar_enum_parentesco_pessoa.sql
ALTER TABLE pessoa
    MODIFY COLUMN parentesco ENUM(
        'CONJUGE','FILHO','PAI_MAE','OUTRO',
        'FILHA','PAI','MAE','AVO','NETO','IRMAO','IRMA','TIO','TIA',
        'SOBRINHO','SOBRINHA','PRIMO','PRIMA','ENTEADO','ENTEADA',
        'GENRO','NORA','SOGRO','SOGRA','CUNHADO','CUNHADA'
    ) NULL;
