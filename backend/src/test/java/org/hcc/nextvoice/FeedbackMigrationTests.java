package org.hcc.nextvoice;

import java.sql.DriverManager;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FeedbackMigrationTests {
    @Test void forwardMigrationPreservesLegacyFeedbackAndBackfillsCentralDestination() throws Exception {
        String url="jdbc:h2:mem:migration_"+UUID.randomUUID()+";MODE=PostgreSQL;DB_CLOSE_DELAY=-1";
        Flyway.configure().dataSource(url,"sa","").locations("classpath:db/migration").target("1").load().migrate();
        UUID publicId=UUID.randomUUID(),request=UUID.randomUUID();
        try(var connection=DriverManager.getConnection(url,"sa","");var insert=connection.prepareStatement("insert into voice_feedback(public_id,owner_subject,request_key,payload_hash,kind,title,description,content_language,status,created_at) values(?,?,?,?,?,?,?,?,?,CURRENT_TIMESTAMP)")){
            insert.setObject(1,publicId);insert.setString(2,"synthetic-legacy-owner");insert.setObject(3,request);insert.setString(4,"a".repeat(64));insert.setString(5,"SUGGESTION");insert.setString(6,"Synthetic legacy title");insert.setString(7,"Synthetic original text preserved across schema upgrade.");insert.setString(8,"en");insert.setString(9,"RECEIVED");assertEquals(1,insert.executeUpdate());
        }
        Flyway.configure().dataSource(url,"sa","").locations("classpath:db/migration").load().migrate();
        try(var connection=DriverManager.getConnection(url,"sa","");var query=connection.createStatement();var rows=query.executeQuery("select * from voice_feedback")){
            assertTrue(rows.next());assertEquals(publicId,rows.getObject("public_id",UUID.class));assertEquals(request,rows.getObject("request_key",UUID.class));
            assertEquals("synthetic-legacy-owner",rows.getString("owner_subject"));assertEquals("Synthetic legacy title",rows.getString("title"));assertEquals("Synthetic original text preserved across schema upgrade.",rows.getString("description"));
            assertEquals("RECEIVED",rows.getString("status"));assertEquals("CENTRAL",rows.getString("destination_type"));assertEquals("central-feedback",rows.getString("destination_id"));assertNull(rows.getString("unit_id"));assertNull(rows.getString("unit_name"));assertFalse(rows.next());
        }
    }
    @Test void audienceMigrationPreservesHistoricalSubmitterMessages() throws Exception {
        String url="jdbc:h2:mem:audience_"+UUID.randomUUID()+";MODE=PostgreSQL;DB_CLOSE_DELAY=-1";
        Flyway.configure().dataSource(url,"sa","").locations("classpath:db/migration").target("1").load().migrate();
        UUID id=UUID.randomUUID();
        try(var connection=DriverManager.getConnection(url,"sa","");var insert=connection.prepareStatement("insert into voice_feedback(public_id,owner_subject,request_key,payload_hash,kind,title,description,content_language,status,created_at) values(?,'synthetic-owner',?,?,'PROBLEM','Legacy case','Legacy case description','en','RECEIVED',CURRENT_TIMESTAMP)")) {
            insert.setObject(1,id);insert.setObject(2,UUID.randomUUID());insert.setString(3,"a".repeat(64));insert.executeUpdate();
        }
        Flyway.configure().dataSource(url,"sa","").locations("classpath:db/migration").target("4").load().migrate();
        try(var connection=DriverManager.getConnection(url,"sa","");var insert=connection.prepareStatement("insert into voice_case_events(id,feedback_id,request_key,payload_hash,operation,message,actor_subject,case_version,created_at) values(?,?,?,?, 'RESPONDED','Existing public response','synthetic-operator',1,CURRENT_TIMESTAMP)")) {
            insert.setObject(1,UUID.randomUUID());insert.setObject(2,id);insert.setObject(3,UUID.randomUUID());insert.setString(4,"b".repeat(64));insert.executeUpdate();
        }
        Flyway.configure().dataSource(url,"sa","").locations("classpath:db/migration").load().migrate();
        try(var connection=DriverManager.getConnection(url,"sa","");var query=connection.createStatement();var rows=query.executeQuery("select message,audience from voice_case_events")) {
            assertTrue(rows.next());assertEquals("Existing public response",rows.getString("message"));assertEquals("SUBMITTER",rows.getString("audience"));assertFalse(rows.next());
        }
    }

}
