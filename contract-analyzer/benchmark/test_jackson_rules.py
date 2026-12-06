"""Exercise LongToJsonConfig from raw xhy sources with the declaration service's jars."""
import os
import subprocess
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
COMMON = ROOT.parent / "xhy-5.11/xhy/xhy-common/src/main/java/com/shy/common"
PROBE = r'''
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shy.common.config.LongToJsonConfig;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import java.time.LocalDate;
import java.util.Date;
import java.util.TimeZone;

class RulesProbe {
    static void check(boolean condition, String what) {
        if (!condition) throw new AssertionError(what);
    }
    public static void main(String[] args) throws Exception {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        Jackson2ObjectMapperBuilder builder = new Jackson2ObjectMapperBuilder();
        new LongToJsonConfig().customConverters().customize(builder);
        ObjectMapper mapper = builder.build();
        check(mapper.readValue("\"1\"", Boolean.class), "Boolean 1");
        check(mapper.readValue("\"true\"", Boolean.class), "Boolean true");
        check(!mapper.readValue("\"TRUE\"", Boolean.class), "Boolean case");
        check(mapper.readValue("\"  \"", Boolean.class) == null, "Boolean blank");
        check(mapper.readValue("10000", Date.class).getTime() == 10000L, "Date milliseconds");
        check(mapper.readValue("\"2025\"", Date.class).getTime() != 2025L, "Date year");
        check(mapper.writeValueAsString(new Date(0)).equals("\"1970-01-01 00:00:00\""), "Date format");
        LocalDate day = LocalDate.of(2025, 5, 11);
        check(mapper.readValue("\"2025-05-11 12:34:56\"", LocalDate.class).equals(day), "LocalDate with time");
        check(mapper.readValue("\"2025-05-11\"", LocalDate.class).equals(day), "LocalDate date only");
        check(mapper.writeValueAsString(day).equals("\"2025-05-11\""), "LocalDate format");
        check(mapper.writeValueAsString(Double.valueOf(1.235)).equals("1.24"), "Double half up");
        check(mapper.writeValueAsString(Double.valueOf(-1.235)).equals("-1.24"), "Negative Double half up");
        check(mapper.writeValueAsString(Double.valueOf(1.2)).equals("1.2"), "Double numeric representation");
        System.out.println("PASS: Boolean, Date, LocalDate, Double (13 Jackson assertions)");
    }
}
'''


def main():
    classpath_file = ROOT / "classpaths/xhy-declare-service.classpath.txt"
    jars = [(classpath_file.parent / line.strip()).resolve()
            for line in classpath_file.read_text(encoding="utf-8-sig").splitlines() if line.strip()]
    classpath = os.pathsep.join(jar.as_posix() for jar in jars)
    lombok = next(jar.as_posix() for jar in jars if jar.name.startswith("lombok-"))
    sources = [COMMON / path for path in ("config/LongToJsonConfig.java", "config/CustomLongSerializer.java",
                                           "util/DateUtils.java", "enums/Constants.java")]
    with tempfile.TemporaryDirectory(prefix="xhy-jackson-") as folder:
        work = Path(folder)
        probe = work / "RulesProbe.java"
        probe.write_text(PROBE, encoding="utf-8")
        # JDK argument files also work when the service classpath exceeds Windows' command-line limit.
        javac_args = ["-encoding", "UTF-8", "-classpath", classpath, "-processorpath", lombok,
                      "-d", work.as_posix(), *(p.as_posix() for p in sources), probe.as_posix()]
        java_args = ["-classpath", work.as_posix() + os.pathsep + classpath, "RulesProbe"]
        for program, arguments in (("javac", javac_args), ("java", java_args)):
            argfile = work / (program + ".args")
            argfile.write_text("\n".join(f'"{argument}"' for argument in arguments), encoding="utf-8")
            subprocess.run([program, "@" + str(argfile)], check=True)


if __name__ == "__main__":
    main()
