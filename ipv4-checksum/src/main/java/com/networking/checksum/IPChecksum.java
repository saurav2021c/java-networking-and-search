package com.networking.checksum;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class IPChecksum {

	// Method to calculate checksum
	public static int calculate(byte[] input) {
		long checksum = 0;
		int length = input.length;
		int i = 0;

		// Sum 16-bit words, treating the IPv4 checksum field as zero.
		while (length > 1) {
			int word = i == 10 ? 0 : (((input[i] << 8) & 0xFF00) | (input[i + 1] & 0xFF));
			checksum += word;
			i += 2;
			length -= 2;
		}

		// If data length is odd, add the last byte with padding
		if (length > 0) {
			checksum += (input[i] << 8 & 0xFF00);
		}

		// Fold 32-bit sum to 16 bits by adding carry
		while ((checksum >> 16) > 0) {
			checksum = (checksum & 0xFFFF) + (checksum >> 16);
		}

		// Return one's complement of the result
		return (int) (~checksum & 0xFFFF);
	}

	public static void main(String[] args) {
		if (args.length != 1) {
			System.out.println("Usage: IPChecksum <path_to_binary_file>");
			System.exit(1);
		}

		String filePath = args[0];

		try (FileInputStream fis = new FileInputStream(new File(filePath))) {
			byte[] data = fis.readAllBytes();

			if (data.length < 20) {
                throw new IOException("Expected an IPv4 header of at least 20 bytes.");
            }

            // Assuming the IP header is 20 bytes and the checksum is located at bytes 10 and 11
			int expectedChecksum = ((data[10] & 0xFF) << 8) | (data[11] & 0xFF);

			int calculatedChecksum = calculate(data);

			if (expectedChecksum == calculatedChecksum) {
				// Checksum matches, return nothing
				System.exit(0);
			} else {
				// Output the expected and actual checksums
				System.out.println("Expected checksum 0x" + Integer.toHexString(expectedChecksum) +
						" actual checksum 0x" + Integer.toHexString(calculatedChecksum));
				System.exit(1);
			}

		} catch (IOException e) {
			System.out.println("Error: " + e.getMessage());
			System.exit(1);
		}
	}
}
