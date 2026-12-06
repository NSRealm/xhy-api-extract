"""Regression checks for table access in MySQL UPDATE mapper statements."""

import sys
import unittest
from pathlib import Path
from xml.etree import ElementTree as ET

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "scripts"))
from parse_mybatis_xml import REPO, collect_sql_text, extract_read_write_tables


class UpdateTargetsTest(unittest.TestCase):
    def assert_tables(self, sql, reads, writes):
        diagnostics = []
        found_reads, found_writes = extract_read_write_tables(sql, "UPDATE", unresolved=diagnostics)
        self.assertCountEqual(found_reads, reads)
        self.assertCountEqual(found_writes, writes)
        self.assertEqual(diagnostics, [])

    def test_company_mapper_updates(self):
        path = REPO / "xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml"
        statements = {e.get("id"): e for e in ET.fromstring(path.read_text(encoding="utf-8-sig"))}
        self.assert_tables(
            collect_sql_text(statements["updateRegistrationCompanyName"], {}, set()),
            ("xhy_practitioner_registration", "xhy_practitioner", "xhy_actor_type_ref",
             "xhy_practitioner_type_config", "xhy_company"),
            ("xhy_form_answer",),
        )
        self.assert_tables(
            collect_sql_text(statements["updateStaffCompanyName"], {}, set()),
            ("xhy_company",), ("xhy_user", "xhy_form_answer"),
        )

    def test_quoted_aliases_and_multiple_assignments(self):
        self.assert_tables("""
            UPDATE LOW_PRIORITY IGNORE `demo`.`left_rows` AS `L`
            JOIN `demo`.`right_rows` AS `R` ON L.id = R.id
            JOIN lookup_rows src ON R.id = src.id
            SET `r`.message = CONCAT('WHERE, JOIN misleading', src.val),
                `L`.version = COALESCE(L.version, 0) + 1
            WHERE L.id = #{id}
        """, ("lookup_rows",), ("right_rows", "left_rows"))

    def test_read_dependencies_in_derived_table_and_subquery(self):
        self.assert_tables("""
            UPDATE target_rows t LEFT JOIN
                (SELECT s.id FROM source_rows s JOIN source_opts o ON s.id = o.id) src
                ON t.id = src.id
            SET t.pos = (SELECT MAX(p.pos) FROM positions p)
            WHERE t.expires = EXTRACT(DAY FROM t.updated_at)
        """, ("source_rows", "source_opts", "positions"), ("target_rows",))

    def test_dynamic_set_and_unqualified_single_table_update(self):
        statement = ET.fromstring("""
            <update>UPDATE ordinary_rows <set><if test="value != null">
                value = #{value},
            </if></set> WHERE id = #{id}</update>
        """)
        self.assert_tables(collect_sql_text(statement, {}, set()), (), ("ordinary_rows",))
        self.assert_tables("UPDATE ordinary_rows SET ${columnName} = #{value}", (), ("ordinary_rows",))

    def test_unknown_target_keeps_proven_assignments(self):
        diagnostics = []
        reads, writes = extract_read_write_tables("""
            UPDATE lead_rows l JOIN joined_rows j ON l.id = j.id
            SET j.flag = 1, ambiguous_column = 2
        """, "UPDATE", unresolved=diagnostics)
        self.assertEqual(reads, ["lead_rows"])
        self.assertEqual(writes, ["joined_rows"])
        self.assertTrue(diagnostics)

    def test_insert_on_duplicate_key_update_does_not_capture_columns(self):
        path = REPO / "xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/XhyInvoiceRetryMapper.xml"
        statements = {e.get("id"): e for e in ET.fromstring(path.read_text(encoding="utf-8-sig"))}
        sql = collect_sql_text(statements["upsertBatch"], {}, set())
        reads, writes = extract_read_write_tables(sql, "INSERT")
        self.assertEqual(reads, [])
        self.assertEqual(writes, ["xhy_invoice_retry"])
        self.assertNotIn("fail_type", writes)


if __name__ == "__main__":
    unittest.main()
