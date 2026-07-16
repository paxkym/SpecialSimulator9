import ghidra.pcode.emu.*;
import ghidra.pcode.exec.AnnotatedPcodeUseropLibrary;
import ghidra.pcode.exec.PcodeExecutorState;
import ghidra.pcode.exec.PcodeUseropLibrary;
import ghidra.pcode.exec.AnnotatedPcodeUseropLibrary.PcodeUserop;
import ghidra.pcode.exec.trace.TraceEmulationIntegration.Writer;
import ghidra.pcode.utils.Utils;
import ghidra.program.database.ProgramDB;
import ghidra.program.database.mem.MemoryMapDB;
import ghidra.program.disassemble.Disassembler;
import ghidra.program.model.address.Address;
import ghidra.program.model.address.AddressOutOfBoundsException;
import ghidra.program.model.address.AddressOverflowException;
import ghidra.program.model.address.AddressRange;
import ghidra.program.model.address.AddressSet;
import ghidra.program.model.address.AddressSpace;
import ghidra.program.model.lang.*;
import ghidra.program.model.listing.*;
import ghidra.program.model.mem.MemoryAccessException;
import ghidra.program.model.mem.MemoryBlock;
import ghidra.program.model.mem.MemoryConflictException;
import ghidra.program.model.pcode.Varnode;
import ghidra.program.util.DefaultLanguageService;
import ghidra.util.exception.CancelledException;
import ghidra.util.task.TaskMonitor;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Vector;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import ghidra.GhidraApplicationLayout;
import ghidra.app.plugin.core.debug.service.emulation.DefaultEmulatorFactory;
import ghidra.app.script.GhidraScript;
import ghidra.app.services.DebuggerEmulationService;
import ghidra.debug.api.emulation.EmulatorFactory;
import ghidra.debug.api.emulation.PcodeDebuggerAccess;
import ghidra.framework.Application;
import ghidra.framework.ApplicationConfiguration;
import ghidra.framework.store.LockException;

public class SpecialSimulator9 {
	ProgramDB program9;
	ProgramDB program11;
	byte[] boot9 = Files.readAllBytes(Path.of("/Users/cosikym/Downloads/3ds_backup/backups/boot9.bin"));
	byte[] boot11 = Files.readAllBytes(Path.of("/Users/cosikym/Downloads/3ds_backup/backups/boot11.bin"));
	PcodeEmulator emulator9;
	PcodeEmulator emulator11;
	PcodeThread<byte[]> thread9;
	PcodeThread<byte[]> thread11;
	AddressSpace ram9;
	AddressSpace ram11;
	Disassembler disassembler11;
	Disassembler disassembler9;
	JFrame window = new JFrame("Special Simulator");
	JPanel panel9 = new JPanel();
	JPanel panel11 = new JPanel();
	
	JLabel labell = new JLabel();
	JLabel labelr = new JLabel();
	
	final int wid = window.getWidth();
	final int hei = window.getHeight();
	
	JComboBox<String> ramchoose9 = new JComboBox<String>();
	JTextArea assembly9text = new JTextArea();
	JScrollPane scroll9 = new JScrollPane(assembly9text);
	
	int tx9;
	int tx11;
	long address9 = 0xffff0000;
	long address11 = 0x00000000;
	
	byte[] sharedIo = new byte[0x165000];

	
	public static class CP15Lib extends AnnotatedPcodeUseropLibrary<byte[]> {
			long savevalue = 0;

			public CP15Lib() {
				super();
			}

			@PcodeUserop
			public long coproc_movefrom_Control() {
				return savevalue;
			}

			@PcodeUserop
			public void coproc_moveto_Control(long input) {
				savevalue = input;
				return;
			}

			@PcodeUserop
			public void coproc_moveto_Invalidate_Entire_Instruction(long input) {
				int d = 0;
				int r = d;
				return;
			}

			@PcodeUserop
			public void coproc_moveto_Invalidate_Entire_Data_cache(long input) {
				int d = 0;
				int r = d;
				return;
			}

			@PcodeUserop
			public void coproc_moveto_Data_Synchronization(long input) {
				int d = 0;
				int r = d;
				return;
			}

			@PcodeUserop
			public void coprocessor_moveto(byte input1, byte input2, byte input3, Varnode input4, Varnode input5,
					Varnode input6) {
				int d = 0;
				int r = d;
				return;
			}

			@PcodeUserop
			public void coproc_moveto_Translation_table_base_1(long input) {
				int d = 0;
				int r = d;
				return;
			}

			@PcodeUserop
			public void coproc_moveto_Translation_table_base_0(long input) {
				int d = 0;
				int r = d;
				return;
			}

			@PcodeUserop
			public void coproc_moveto_Domain_Access_Control(long input) {
				int d = 0;
				int r = d;
				return;
			}

			@PcodeUserop
			public void coproc_moveto_Invalidate_Data_Cache_by_MVA(long input) {
				int d = 0;
				int r = d;
				return;
			}
			
			@PcodeUserop
			public void coproc_moveto_Invalidate_Entire_Data_by_MVA(long input) {
				int d = 0;
				int r = d;
				return;
			}
			
			

			@PcodeUserop
			public void coprocessor_function2(byte input1, byte input2, byte input3, Varnode input4, Varnode input5,
					Varnode input6) {
				int d = 0;
				int r = d;
				return;
			}

			@PcodeUserop
			public long cp15_mrc(long crn, long crm, long opc1, long opc2) {

				return 0;
			}
		}

	  public static class CP11Lib extends AnnotatedPcodeUseropLibrary<byte[]> {
		  long controlRegister = 0x00054078;
		  long auxiliaryRegister = 0x0000000F;
		  long accessControlRegister = 0x00000000;
		  long translationTableBase0 = 0x00000000;
		  long translationTableBase1 = 0x00000000;
		  long translationTableBaseControl = 0x00000000;
		  long domainAccessControl = 0x00000000;


		  
		  
		    public CP11Lib() {
		        super();
		    }

		    @PcodeUserop
		    public long coproc_movefrom_Peripheral_System(long input1, Varnode input2, long input3) {
		    	return 0l;
		    }
		    
		    
		    
		    @PcodeUserop
		    public long coproc_moveto_Peripheral_System(long input, long input2, Varnode input3, long input4) {
		    	return 0l;
		    }
		    
		    @PcodeUserop
		    public void WaitForInput() {
		    	int d = 0;
		    	int r = d;
		    	return;
		    }
		    
		    
		    @PcodeUserop
		    public void coproc_moveto_Invalidate_Entire_Instruction(long input) {
		    	int d = 0;
		    	int r = d;
		    	return;
		    }
		    
		    @PcodeUserop
		    public void coproc_moveto_Invalidate_Entire_Data_cache(long input) {
		    	int d = 0;
		    	int r = d;
		    	return;
		    }
		    
		    
		    @PcodeUserop
		    public void coproc_moveto_Data_Synchronization(long input) {
		    	int d = 0;
		    	int r = d;
		    	return;
		    }

		    @PcodeUserop
		    public void coprocessor_moveto(byte input1, byte input2, byte input3, Varnode input4, Varnode input5, Varnode input6) {
		    	int d = 0;
		    	int r = d;
		    	return;
		    }
		    
		   
		    @PcodeUserop
		    public void coproc_moveto_Invalidate_Data_Cache_by_MVA(long input) {
		    	int d = 0;
		    	int r = d;
		    	return;
		    }
		    
		    @PcodeUserop
		    public void coprocessor_function2(byte input1, byte input2, byte input3, Varnode input4, Varnode input5, Varnode input6) {
		    	int d = 0;
		    	int r = d;
		    	return;
		    }
		    
		    
		    @PcodeUserop
		    public void WaitForInterrupt() {
		    	return;
		    }
		    
		    
		    
		    @PcodeUserop
		    public long coproc_movefrom_Identification_registers(long input1, Varnode input2) {
		    	return 0l;
		    }
		    
		    @PcodeUserop
		    public void coproc_moveto_Domain_Access_Control(long input) {
		    	domainAccessControl = input;
		    	return;
		    }
		    
		    @PcodeUserop
		    public void coproc_moveto_Translation_table_base_1(long input) {
		    	translationTableBase1 = input;
		    	return;
		    }
		    @PcodeUserop
		    public void coproc_moveto_Translation_table_base_0(long input) {
		    	translationTableBase0 = input;
		    	return;
		    }
		    @PcodeUserop
		    public void coproc_moveto_Translation_table_control(long input) {
		    	translationTableBaseControl = input;
		    	return;
		    }
		    
		    @PcodeUserop
		    public long coproc_movefrom_Auxiliary_Control() {
		    	return auxiliaryRegister;
		    }
		    @PcodeUserop
		    public void coproc_moveto_Auxiliary_Control(long input) {
		    	auxiliaryRegister = input;
		    	return;
		    }
		    
		    @PcodeUserop
		    public void coproc_moveto_Coprocessor_Access_Control(long input) {
		    	accessControlRegister = input;
		    	return;
		    }
		    @PcodeUserop
		    public long coproc_movefrom_Coprocessor_Access_Control() {
		    	return accessControlRegister;
		    }

		    @PcodeUserop
		    public long coproc_movefrom_Control() {
		    	return controlRegister;
		    }
		    @PcodeUserop
		    public void coproc_moveto_Control(long input) {
		    	controlRegister = input;
		    	return;
		    }

	    }
	
	public void initBoot9() throws Exception {
		Application.initializeApplication(new GhidraApplicationLayout(), new ApplicationConfiguration());
		LanguageService ls = DefaultLanguageService.getLanguageService();
		Language lang = ls.getLanguage(new LanguageID("ARM:LE:32:v5t"));
		emulator9 = new PcodeEmulator(lang) {
			@Override
			protected PcodeUseropLibrary<byte[]> createUseropLibrary() {
				PcodeUseropLibrary<byte[]> base = super.createUseropLibrary();
                return base.compose(new CP15Lib());
			}
		};
		thread9 = emulator9.newThread();
		CompilerSpec cs = lang.getDefaultCompilerSpec();
		Object consumer = new Object();
		program9 = new ProgramDB("MyProgram", lang, cs, consumer);

		tx9 = program9.startTransaction("Create RAM");
		try {
			ram9 = program9.getAddressFactory().getDefaultAddressSpace();

			Address start = ram9.getAddress(0xffff0000);
			program9.getMemory().createInitializedBlock("PRIVATE", ram9.getAddress(0x17e00000), 0x2000, (byte) 0, TaskMonitor.DUMMY, false);
//			program9.getMemory().createInitializedBlock("I/O", ram9.getAddress(0x10000000), 0x4018e0, (byte) 0, TaskMonitor.DUMMY, false);
			program9.getMemory().createInitializedBlock("REGION0", ram9.getAddress(0x1fff0000), 0x8000000, (byte) 0, TaskMonitor.DUMMY, false);
			program9.getMemory().createInitializedBlock("I/O", ram9.getAddress(0x10000000), 0x400000, (byte) 0, TaskMonitor.DUMMY, false);
			program9.getMemory().createInitializedBlock("REGION2", ram9.getAddress(0x07ff0000), 0x100000, (byte) 0, TaskMonitor.DUMMY, false);
			program9.getMemory().createInitializedBlock("REGION4", ram9.getAddress(0xffef0000), 0x4000, (byte) 0, TaskMonitor.DUMMY, false);
			program9.getMemory().createInitializedBlock("REGION5", ram9.getAddress(0x07fe8000), 0x8000, (byte) 0, TaskMonitor.DUMMY, false);
			program9.getMemory().createInitializedBlock("REGION6", start, 0x10000, (byte) 0, TaskMonitor.DUMMY, false);
			program9.getMemory().createInitializedBlock("REGION7", ram9.getAddress(0xfff00000), 0x4000, (byte) 0, TaskMonitor.DUMMY, false);

			
			MemoryMapDB mem = program9.getMemory();
			MemoryBlock block = mem.getBlock("REGION6");
			mem.setBytes(block.getStart(), boot9);
			
			PcodeExecutorState<byte[]> state = emulator9.getSharedState();
			state.setVar(start, boot9.length, true, boot9);
//			state.setVar(mem.getBlock("REGION7").getStart(), (int) mem.getBlock("REGION7").getSize(), true, new byte[(int) mem.getBlock("REGION7").getSize()]);

			thread9.setCounter(start);
			disassembler9 = Disassembler.getDisassembler(program9, TaskMonitor.DUMMY, null);
//			thread9.getExecutor().getState(). .mapRegion(0x10000000, sharedIo);

		} finally {

		}
	}

	
	public void initBoot11() throws Exception {
		LanguageService ls = DefaultLanguageService.getLanguageService();
		Language lang = ls.getLanguage(new LanguageID("ARM:LE:32:v6"));
		emulator11 = new PcodeEmulator(lang) {
			@Override
			protected PcodeUseropLibrary<byte[]> createUseropLibrary() {
				PcodeUseropLibrary<byte[]> base = super.createUseropLibrary();
                return base.compose(new CP11Lib());
			}
		};
		thread11 = emulator11.newThread();
		CompilerSpec cs = lang.getDefaultCompilerSpec();
		Object consumer = new Object();
		program11 = new ProgramDB("MyProgram", lang, cs, consumer);

		tx11 = program11.startTransaction("Create RAM");
		try {
			ram11 = program11.getAddressFactory().getDefaultAddressSpace();

			Address start = ram11.getAddress(0x0000000);
			program11.getMemory().createInitializedBlock("PRIVATE", ram11.getAddress(0x17e00000), 0x2000, (byte) 0, TaskMonitor.DUMMY, false);
			program11.getMemory().createInitializedBlock("MAIN", ram11.getAddress(0x00000000), 0x10000, (byte) 0, TaskMonitor.DUMMY, false);
			program11.getMemory().createInitializedBlock("MIRR", ram11.getAddress(0x00010000), 0x10000, (byte) 0, TaskMonitor.DUMMY, false);
			program11.getMemory().createInitializedBlock("I/O", ram9.getAddress(0x10000000), 0x4000000, (byte) 0, TaskMonitor.DUMMY, false);


			MemoryMapDB mem = program11.getMemory();
			mem.setBytes(mem.getBlock("MAIN").getStart(), boot11);
			mem.setBytes(mem.getBlock("MIRR").getStart(), boot11);
			mem.setBytes(ram11.getAddress(0x17e00000), new byte[0x2000]);
			mem.setBytes(ram11.getAddress(0x17e0010c), new byte[] {(byte)0xff, 0x03, 0x00, 0x00});
			mem.setBytes(ram11.getAddress(0x17e01208), new byte[] {(byte)0xff, (byte)0xff, (byte)0xff, (byte)0xff});
//			mem.setBytes(ram11.getAddress(0x17e00180), new byte[] {0x00, 0x00, (byte)0xff, (byte)0xff});
//			mem.setBytes(ram11.getAddress(0x17e00c00), new byte[] {(byte)0xaa, (byte)0xaa, (byte)0xaa, (byte)0xaa});
//			mem.setBytes(ram11.getAddress(0x17e00c04), new byte[] {(byte)0x28, (byte)0x00, (byte)0x00, (byte)0x00});



			mem.setBytes(ram9.getAddress(0x10000000), new byte[0x4000000]);


//			mem.setBytes(ram9.getAddress(0x10161001), new byte[] {0, 0, 0, 0});



			
			PcodeExecutorState<byte[]> state = emulator11.getSharedState();
			state.setVar(start, boot11.length, true, boot11);
			state.setVar(ram11.getAddress(0x0010000), boot11.length, true, boot11);
			state.setVar(ram11.getAddress(0x17e00000), 0x2000, true, new byte[0x2000]);
			state.setVar(ram11.getAddress(0x17e0010c), 4, true, new byte[] {(byte)255, 0x03, 0x00, 0x00});
			state.setVar(ram11.getAddress(0x17e01208), 4, true, new byte[] {(byte)0xff, (byte)0xff, (byte)0xff, (byte)0xff});
//			state.setVar(ram11.getAddress(0x17e00180), 4, true, new byte[] {0x00, 0x00, (byte)0xff, (byte)0xff});
//			state.setVar(ram11.getAddress(0x17e00c00), 4, true, new byte[] {(byte)0xaa, (byte)0xaa, (byte)0xaa, (byte)0xaa});
//			state.setVar(ram11.getAddress(0x17e00c04), 4, true, new byte[] {(byte)0x28, (byte)0x00, (byte)0x00, (byte)0x00});

			
			
//			state.setVar(ram11.getAddress(0x10000000), 0x4000000, true, new byte[0x4000000]);

//			state.setVar(ram9.getAddress(0x10161001), 4, true, new byte[] {0, 0, 0, 0});

			disassembler11 = Disassembler.getDisassembler(program11, TaskMonitor.DUMMY, null);

			thread11.setCounter(start);

		} finally {

		}
	}

	public void linkIo(boolean which) {
		
	}
	
 	public void nochange() throws Exception {
		MemoryMapDB mem = program11.getMemory();
		PcodeExecutorState<byte[]> state = emulator11.getSharedState();
		
			tx11 = program11.startTransaction("Create RAM");
//		if(mem.getByte(ram9.getAddress(0x10161001)) != 0) {
			mem.setBytes(ram11.getAddress(0x10161001), new byte[] {0, 0, 0, 0});
			state.setVar(ram11.getAddress(0x10161001), 4, true, new byte[] {0, 0, 0, 0});
//		}

			program11.endTransaction(tx11, true);

	}

	public void initWindow() {
		JTextArea assembly9text = new JTextArea(70, 30);
		assembly9text.setEditable(false);
		assembly9text.setLineWrap(true);

		


			String[] items = {"Region 0 (20000000-27ffffff)", "Region 1 (10000000-1fffffff)", "Region 2 (08000000-8100000) ", "Region 4 (FFF00000-FFF04000)", "Region 5 (07FF8000-8000000)", "Region 6 (ffff0000-ffffffff)", "Region 7 (1FFFE000-1FFFE800)"};
			JComboBox<String> comboBox = new JComboBox<>(items);
			comboBox.setEditable(true);
			
			comboBox.addActionListener(new ActionListener() {
			boolean debounce = false;
			@Override
			public void actionPerformed(ActionEvent e) {
			JComboBox<String> cb = (JComboBox<String>) e.getSource();
			String selectedItem = (String) cb.getSelectedItem();

			if(Arrays.asList(items).contains(selectedItem)) {	
			;
			System.out.println("Selected item: " + selectedItem);
			}
			
			}
			});
			
			scroll9.setPreferredSize(new Dimension(wid/4, hei/4));
			panel9.add(comboBox, BorderLayout.NORTH);
			panel9.add(scroll9, BorderLayout.CENTER);
		
//			window.setVisible(true)


		
		window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		window.setResizable(false);
		window.add(panel9, BorderLayout.LINE_START);
		window.add(panel11, BorderLayout.LINE_END);
		window.setExtendedState(JFrame.MAXIMIZED_BOTH);
		window.setUndecorated(true);
//		window.setSize(null);
		window.setExtendedState(JFrame.MAXIMIZED_BOTH); 
//		GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().setFullScreenWindow(window);
		window.setVisible(true);
	}
	
	public void updateBoot9() {
		
	}

	public void printRegisters() throws Exception {
//		thread9.getState().getVar(program9.getRegister("r0"), null);
		
//		byte[] val = new byte[program9.getRegister("r0").getMinimumByteSize()];
		
//		program9.getMemory().getByte(program9.getRegister("r0").getAddress());
//		ram9.getAddress(program9.getRegister("r0").getAddress().getOffset());
		String out = "<html>";
//		System.out.print(thread9.getCounter());
//		System.out.print(": ");
		for (int i = 0; i <= 12; i++) {
		    Register reg = program9.getRegister("r" + i);
		    byte[] value = thread9.getState().getVar(reg, null);

		    out += (reg.getName() + " = " + Integer.toHexString((int) Utils.byte_swap(Utils.bytesToLong(value, value.length, true), 4))+"<br/>");
//		    System.out.println((reg.getName() + " = " + Integer.toHexString((int) Utils.byte_swap(Utils.bytesToLong(value, value.length, true), 4))));
		}
		
//		System.out.println();
		labelr.setText(out+"</html>");////fff039a4, fff03984
		
//		var registerValues = thread9.getState().getRegisterValues();
//		Iterator<Register> iter = registerValues.keySet().iterator();
//		Register current;
//		while(iter.hasNext()){
//			 current = iter.next();
//			 System.out.print(current.getName());
//			 System.out.print(": ");
//			 if(current.getName().contentEquals("r0")) {
//			 System.out.println(thread9.getState().getVar(program9.getRegister("r0"), null));
//			 }
//		}
	}
	
	void setAddress11(long address, byte value) {
		thread11.getExecutor().getState().setVar(ram11.getAddress(address), 1, false, thread11.getExecutor().getArithmetic().fromConst(value, 1));

	}
	
	void setAddress11(long address, long value) {
		thread11.getExecutor().getState().setVar(ram11.getAddress(address), 4, false, thread11.getExecutor().getArithmetic().fromConst(value, 4));

	}
	
	void setAddress9(long address, byte value) {
		thread9.getExecutor().getState().setVar(ram9.getAddress(address), 1, false, thread9.getExecutor().getArithmetic().fromConst(value, 1));

	}
	
	void setAddress9(long address, long value) {
		thread9.getExecutor().getState().setVar(ram9.getAddress(address), 4, false, thread9.getExecutor().getArithmetic().fromConst(value, 4));

	}
	
	void printAddressRange(long start, long length) {
		byte[] bytesArr = ((thread9.getExecutor().getState().getVar(ram9.getAddress(start), (int)(length), false, null)));
		for(int i = 0;i<length;i++) {
			try {
				System.out.printf("%2x",(bytesArr[i]));
				System.out.print(", ");

			} catch (AddressOutOfBoundsException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		System.out.println();
	}

	String addressRange(long start, long length) {
		String out = "";
		byte[] bytesArr = ((thread9.getExecutor().getState().getVar(ram9.getAddress(start), (int)(length), false, null)));
		for(int i = 0;i<length;i++) {
			try {
				out += (Integer.toString(Byte.toUnsignedInt(bytesArr[i]),16));
				out += (", ");

			} catch (AddressOutOfBoundsException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		out += "\n";
		return out;
	}
	
	void printAddresses9(long start, long end) {
		byte[] bytesArr = ((thread9.getExecutor().getState().getVar(ram9.getAddress(start), (int)(end-start), false, null)));
		for(int i = 0;i<end-start;i++) {
			try {
				System.out.print(Integer.toHexString((int)(start+i)));
				System.out.print(": ");
				System.out.printf("%2x\n",(bytesArr[i]));

			} catch (AddressOutOfBoundsException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}
	
	void printAddresses11(long start, long end) {
		byte[] bytesArr = ((thread11.getExecutor().getState().getVar(ram11.getAddress(start), (int)(end-start), false, null)));
		for(int i = 0;i<end-start;i++) {
			try {
				System.out.print(Integer.toHexString((int)(start+i)));
				System.out.print(": ");
				System.out.printf("%2x\n",(bytesArr[i]));

			} catch (AddressOutOfBoundsException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}
	
	byte readAddress9(long start) {
		@SuppressWarnings(value = { "" })
		byte[] bytesArr = ((thread9.getExecutor().getState().getVar(ram9.getAddress(start), 4, false, null)));
		return bytesArr[0];
	}
	
	byte readAddress11(long start) {
		byte[] bytesArr = ((thread11.getExecutor().getState().getVar(ram11.getAddress(start), 4, false, null)));
		return bytesArr[0];
	}
	
	public void fixAddresses() {
		setAddress11(0x10144001, 0x00);
		setAddress11(0x10163000, readAddress9(0x10008001));
		setAddress9(0x10008000, readAddress11(0x10163001));
		
		setAddress11(0x1016300C, readAddress9(0x10008008));
		setAddress9(0x1000800C, readAddress11(0x10163008));

		
		setAddress11(0x10163005, readAddress9(0x10008004));
		setAddress9(0x10008005, readAddress9(0x10163004));
		
		

		
	
		//stubs
		setAddress9(0x10009000, 0xffff8c4f);
		setAddress9(0x1000a000, 0x80000000);
		setAddress9(0xFFF00318, 0xffffffff);
		setAddress9(0x1000601c, 0x00000000);
		setAddress9(0x1000601d, 0x00000000);// 2268
		
		//Test
		setAddress9(0x1000A040, 0xFFFFFFFF);// 2268






	}
	byte previous = 0;
	ArrayList<String> keys = new ArrayList<String>();
	int currentKey = 0;
	int prevKey = 1;

	public void doStep() throws Exception{
		step9();
		step11();
		step11();
//		System.out.print(program11.getMemory().getByte(ram11.getAddress(0x10161000)));
//		System.out.print(program11.getMemory().getByte(ram11.getAddress(0x04101610)));
//		System.out.print(program11.getMemory().getByte(ram11.getAddress(0x01101614)));
//		System.out.print(program11.getMemory().getByte(ram11.getAddress(0x10160ffd)));
		
		printRegisters();
//		printAddresses9(0x10004020,0x10004021);

//		printAddresses9(0xFFF00318, 0xFFF0031c);
//		printAddresses9(0x10009100, 0x1000910d);//ffff934c
//		printAddresses11(0x10163001, 0x10163002);
//		printAddresses9(0x10008004, 0x10008006);
//		printAddresses11(0x10163004, 0x10163006);

		labell.setText("<html>PC: "+Integer.toHexString((int)address9)+"<br/>Slot: "+addressRange(0x10009011, 1)+"<br/>Mode: "+addressRange(0x10009000, 4)+"<br/>NormalKey: "+addressRange(0x10009100, 4)+"<br/>KeyX: "+addressRange(0x10009104, 4)+"<br/>KeyY: "+addressRange(0x10009108, 4)+"<br/>MAC: "+addressRange(0x10009030, 16)+"<br/>Nonce: "+addressRange(0x10009020, 16)+"<br/>Special:"+addressRange(0xfff03984, 4)+"</html>");
		
		if(readAddress9(0x10009011) != previous) {
			currentKey = readAddress9(0x10009011);
			System.out.print(Integer.toHexString((int)address9));
			System.out.print("Slot:");
			System.out.println(Integer.toBinaryString(Byte.toUnsignedInt(readAddress9(0x10009011))));
			System.out.print("Value:");
			System.out.println(addressRange(0x10009108, 4));
//						
			
//			if(currentKey != prevKey) {
//				keys.add(Integer.toBinaryString(Byte.toUnsignedInt(readAddress9(0x10009011))));
//				keys.add("");
//			}
//			
//			keys.set(keys.size()-1, keys.getLast()+addressRange(0x10009108, 4));
//
//			
//			prevKey = currentKey;
		}
		previous = readAddress9(0x10009011);
		
//		if(address9 == 0xffff8b86) {
//			System.out.println(keys);
//		}
//		System.out.println("Slot: "+addressRange(0x10009011, 1));
//		System.out.println("KeyX: "+addressRange(0x10009104, 4));
//		System.out.println();
		
//		System.out.print("Slot: ");
//		printAddressRange(0x10009010, 1);
//		System.out.print("Mode: ");
//		printAddressRange(0x10009000, 4);
//		System.out.print("NormalKey: ");
//		printAddressRange(0x10009100, 4);
//		System.out.print("KeyX: ");
//		printAddressRange(0x10009104, 4);
//		System.out.print("KeyY: ");
//		printAddressRange(0x10009108, 4);
//		System.out.print("MAC: ");
//		printAddressRange(0x10009030, 16);
//		System.out.print("Nonce: ");
//		printAddressRange(0x10009020, 16);


	}
	
	public SpecialSimulator9() throws Exception {
		keys.add("");
		keys.add("");

		initBoot9();
		initBoot11();
//		performDisassemble9();
//		performDisassemble11();

		JFrame frame = new JFrame("Simulator");
		JPanel panel = new JPanel();
		frame.setResizable(false);
		frame.setSize(600, 400);
		panel.setLayout(new BorderLayout());
		panel.add(labell, BorderLayout.WEST);
		panel.add(labelr, BorderLayout.EAST);
		frame.add(panel);
		frame.setVisible(true);
		
		byte prev = 0;
		
		for (int i = 0; i < 3315900; i++) {
//			System.out.print("-- Iteration: ");
//			System.out.print(i);
//			System.out.println(" --");
			doStep();
			
			if(readAddress9(0x1000402f) != 0) {
				return;
			}
			
//			if((int)address9 == 0xFFFF9344) {
//				System.out.println("Destination arrived at!!!!!!!!!!!1\n\nHooray!!!!!!\n");
//				break;
//			}
			
//			if(prev != 0 && readAddress9(0xfff03984) == 0) {
//				System.out.println("-- END --");
//				for(int i2 = 0;i2<20;i2++) {
//					doStep();
//				}
//				break; //29
//			}
//			
//			if(readAddress9(0x10009010) != 0x06 && readAddress9(0x10009010) != 0x3f && readAddress9(0x10009010) != 0x00) {
//			for(int i2 = 0;i2<20;i2++) {
//				doStep();
//			}
//			break;
//		}
//			if(readAddress9(0x10009030) != 0x00) {
//				for(int i2 = 0;i2<20;i2++) {
//					doStep();
//				}
//				break;
//			}
			prev = readAddress9(0x10009104); //8b8c, 8b14, 8b74, 8bec, 8c04

//			System.out.print("\033[H\\033[2J");
		}
//		program11.getMemory().setBytes(ram11.getAddress(0x10144001), new byte[] {1, 1, 1, 1});
		
//		System.out.println(program11.getListing().getDataAt(ram11.getAddress(0x00000000)));
//		System.out.println(program11.getListing().getInstructionAt(ram11.getAddress(0x0010028)));

		System.out.println("Done");

//		initWindow();
	}

	public void step9() {

		//AXI patch
		setAddress9(0x1ffe8040, readAddress11(0x1ffe8040));
		
//		System.out.print(thread9.getCounter());
//		System.out.print(": ");
		Register tmode = program9.getRegister("TMode");
//		thread9.getExecutor().getState().setVar(ram9, 0x10000000, sharedIo.length, false, sharedIo);


//		thread11.overrideContextWithDefault();
//		thread11.getContext().assign(program11.getRegister("TMode"), null);
		RegisterValue thumb =  new RegisterValue(program9.getRegister("TMode"), BigInteger.ONE);
		disassembler9.pseudoDisassembleBlock(program9.getAddressFactory().getDefaultAddressSpace().getAddress(address9), thumb, 1).getInstructionAt(thread9.getCounter());
		System.out.println(disassembler9.pseudoDisassembleBlock(program9.getAddressFactory().getDefaultAddressSpace().getAddress(address9), thumb, 1).getInstructionAt(thread9.getCounter()));
		
		fixAddresses();
		
		thread9.stepInstruction();
		address9 = thread9.getCounter().getUnsignedOffset();
//		nochange();
//		sharedIo = ((thread9.getExecutor().getState().getVar(ram9.getAddress(0x10000000), (int)(sharedIo.length), false, null)));
		

	}

	public void step11() throws Exception{
		
		//AXI patch
		setAddress11(0x1ffe8040, readAddress9(0x1ffe8040));
		
//		System.out.print(thread11.getCounter());
//		System.out.print(": ");
//		Register tmode = program11.getRegister("TMode");
//		thread11.getExecutor().getState().setVar(ram11, 0x10000000, sharedIo.length, false, sharedIo);
		
//		thread11.overrideContextWithDefault();
//		thread11.getContext().assign(program11.getRegister("TMode"), null);
		RegisterValue thumb =  new RegisterValue(program11.getRegister("TMode"), BigInteger.ONE);
		disassembler11.pseudoDisassembleBlock(program11.getAddressFactory().getDefaultAddressSpace().getAddress(address11), thumb, 1).getInstructionAt(thread11.getCounter());
//		System.out.println(disassembler11.pseudoDisassembleBlock(program11.getAddressFactory().getDefaultAddressSpace().getAddress(address11), thumb, 1).getInstructionAt(thread11.getCounter()));
		
		fixAddresses();
		
		thread11.stepInstruction();
		address11 = thread11.getCounter().getUnsignedOffset();
//		nochange();
//		sharedIo = ((thread11.getExecutor().getState().getVar(ram11.getAddress(0x10000000), (int)(sharedIo.length), false, null)));


	}

	public void performDisassemble9() {
		Address start = program9.getAddressFactory().getDefaultAddressSpace().getAddress(0xffff0000);
		Disassembler disassembler = Disassembler.getDisassembler(program9, TaskMonitor.DUMMY, null);

		for(int i = 0;i<0x10000;i++) {
		disassembler.disassemble(program9.getAddressFactory().getDefaultAddressSpace().getAddress(i+0xffff0000), null);
		}
		disassembler.disassemble(program9.getAddressFactory().getDefaultAddressSpace().getAddress(0xffff2266), new AddressSet(program11.getAddressFactory().getDefaultAddressSpace().getAddress(0xffff0000), program11.getAddressFactory().getDefaultAddressSpace().getAddress(0xffffffff)));

//		System.out.println(program9.getListing().getInstructionAt(start));

	}

	public void performDisassemble11() {
		Address start = program11.getAddressFactory().getDefaultAddressSpace().getAddress(0x00000001);
		Disassembler disassembler = Disassembler.getDisassembler(program11, TaskMonitor.DUMMY, null);
//		disassembler.disassemble(start, null);
//		disassembler.disassemble(program11.getAddressFactory().getDefaultAddressSpace().getAddress(0x00191d0), null);
//		disassembler.disassemble(program11.getAddressFactory().getDefaultAddressSpace().getAddress(0x0010000), new AddressSet(program11.getAddressFactory().getDefaultAddressSpace().getAddress(0x0010000), program11.getAddressFactory().getDefaultAddressSpace().getAddress(0x0020000)));
//		disassembler.disassemble(program11.getAddressFactory().getDefaultAddressSpace().getAddress(0x0010000), null);

		for(int i = 0;i<0x20000;i++) {
		disassembler.disassemble(program11.getAddressFactory().getDefaultAddressSpace().getAddress(i+0x00000001), null);
		}


//		System.out.println(program9.getListing().getInstructionAt(start));

	}

	public static void main(String[] args) throws Exception {
		SpecialSimulator9 app = new SpecialSimulator9();
	}


}

// ffff2268: lsl r0,r0,#0x18




//import javax.swing.*;
//import java.awt.event.ActionEvent;
//import java.awt.event.ActionListener;
//
//public class SpecialSimulator9 {
//public static void main(String[] args) {
//JFrame frame = new JFrame("ComboBox Example");
//frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//frame.setSize(300, 200);
//
//String[] items = {"Item 1", "Item 2", "Item 3"};
//JComboBox<String> comboBox = new JComboBox<>(items);
//comboBox.setEditable(true);
//
//comboBox.addActionListener(new ActionListener() {
//@Override
//public void actionPerformed(ActionEvent e) {
//JComboBox<String> cb = (JComboBox<String>) e.getSource();
//String selectedItem = (String) cb.getSelectedItem();
//System.out.println("Selected item: " + selectedItem);
//}
//});
//
//frame.add(comboBox);
//frame.setVisible(true);
//}
//}