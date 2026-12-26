package com.autonomyegypt.ras.dataaccess;

import com.autonomyegypt.ras.domain.Instruction;
import com.autonomyegypt.ras.domain.InstructionType;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InstructionDA extends BaseDA {
    public InstructionDA(DatabaseConnection database) {
        super(database);
    }

    public String saveInstruction(Instruction instruction, String requestId, String operatorId) {
        String instructionId = nextKey("Instruction", "instructionId", "INS-", 1001);
        instruction.setInstructionId(instructionId);
        String sql = "INSERT INTO Instruction "
                + "(instructionId, requestId, operatorId, instructionType, pathData, issuedAt, videoDelayMs) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        write(sql,
                instructionId,
                requestId,
                operatorId,
                instruction.getInstructionType(),
                instruction.getPathData(),
                instruction.getIssuedAt(),
                instruction.getVideoDelayMs());
        return instructionId;
    }

    public List<Instruction> findByRequest(String requestId) {
        List<Instruction> list = new ArrayList<>();
        String sql = "SELECT instructionId, instructionType, pathData, issuedAt, videoDelayMs "
                + "FROM Instruction WHERE requestId = ? ORDER BY issuedAt ASC, instructionId ASC";
        try (PreparedStatement ps = database.getConnection().prepareStatement(sql)) {
            bind(ps, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Instruction(
                            rs.getString("instructionId"),
                            InstructionType.valueOf(rs.getString("instructionType")),
                            rs.getString("pathData"),
                            parseDateTime(rs.getString("issuedAt")),
                            rs.getInt("videoDelayMs")
                    ));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed reading Instruction list for " + requestId, ex);
        }
        return list;
    }
}
