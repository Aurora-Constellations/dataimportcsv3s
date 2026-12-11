package com.axiom.dataimport

import java.time.LocalDate

import com.axiom.dataimport.csvcodecs.admcodec
import com.axiom.dataimport.util.fieldutils.*
import com.axiom.model.shared.dto.Patient
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import ru.johnspade.csv3s.printer.CsvPrinter
import zio.json.*

class AuroraPatientImportTest extends AnyWordSpec with Matchers:
  private val exampleAdmission = admcodec.ADM(
    id = 1L,
    accountNumber = AccountNumber("EXAMPLE-001"),
    unitNumber = UnitNumber("EXAMPLE-01"),
    name = Name("EXAMPLE,AURORA"),
    sex = "U",
    birthDate = BirthDate("01/01/2000"),
    healthCard = HealthCard(""),
    admitDate = LocalDate.of(2025, 2, 3),
    floor = Floor("DEMO"),
    room = Room("DEMO-01"),
    bed = Bed("A"),
    mrp = MRP(""),
    admittingPhysician = AdmittingPhysician(""),
    primaryCare = PrimaryCare(""),
    familyPrivileges = FamilyPrivileges(""),
    hospitalistFlag = HospitalistFlag(""),
    flag = Flag(""),
    service = Service("DEMONSTRATION"),
    f17 = Field40(""),
    f18 = Field30(""),
    f19 = Field30(""),
    f20 = Field20(""),
    f21 = Field1(""),
    f22 = Field10(""),
    f23 = Field18(""),
    f24 = Field18(""),
    f25 = Field10(""),
    f26 = Field8(""),
    auroraFile = AuroraFile("example.aurora")
  )

  private def encode(admission: admcodec.ADM): String =
    CsvPrinter.withSeparator(';').print(admcodec.encoder.encode(admission)) + ';'

  "Aurora patient import" should {
    "round-trip a synthetic admission" in {
      val encoded = encode(exampleAdmission)
      val decoded = admcodec.decodeADM(Iterator(encoded)).toList

      decoded should have size 1
      decoded.head.id shouldBe exampleAdmission.id
      decoded.head.name.trimmed shouldBe exampleAdmission.name.s
      decoded.head.auroraFile.trimmed shouldBe exampleAdmission.auroraFile.s
      encode(decoded.head) shouldBe encoded
    }

    "reject an admission with a non-numeric ID" in {
      val encoded = encode(exampleAdmission)
      val malformed = "not-a-number" + encoded.drop(encoded.indexOf(';'))

      admcodec.decodeADMtoRow(Iterator(malformed)).next().isLeft shouldBe true
      admcodec.decodeADM(Iterator(malformed)).toList shouldBe empty
    }

    "serialize the mapped patient and its admission ID" in {
      val patient = api.patient(exampleAdmission)

      patient.id shouldBe exampleAdmission.id
      patient.lastName shouldBe "EXAMPLE"
      patient.firstName shouldBe "AURORA"
      patient.admitDate shouldBe Some(exampleAdmission.admitDate.atStartOfDay)
      patient.toJson.fromJson[Patient] shouldBe Right(patient)
    }
  }
