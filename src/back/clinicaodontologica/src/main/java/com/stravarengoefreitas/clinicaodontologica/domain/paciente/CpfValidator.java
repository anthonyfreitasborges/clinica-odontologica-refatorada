package com.stravarengoefreitas.clinicaodontologica.domain.paciente;

public final class CpfValidator {
    private CpfValidator() {}

    public static String normalize(String cpf) {
        return cpf == null ? "" : cpf.replaceAll("\\D", "");
    }

    public static boolean isValid(String cpf) {
        String digits = normalize(cpf);
        if (digits.length() != 11 || digits.chars().allMatch(ch -> ch == digits.charAt(0))) return false;
        for (int size = 9; size <= 10; size++) {
            int sum = 0;
            for (int i = 0; i < size; i++) sum += (digits.charAt(i) - '0') * (size + 1 - i);
            int check = (sum * 10) % 11;
            if (check == 10) check = 0;
            if (check != digits.charAt(size) - '0') return false;
        }
        return true;
    }
}
