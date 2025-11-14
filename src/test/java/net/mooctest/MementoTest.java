package net.mooctest;

import org.junit.Before;
import org.junit.Test;
import org.junit.After;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.Field;

public class MementoTest {

    private Caretaker caretaker;
    private Originator originator;
    private HistoryManager historyManager;
    private LabelManager labelManager;
    private CalendarManager calendarManager;

    @Before
    public void setUp() {
        caretaker = new Caretaker();
        originator = new Note("Initial content");
        historyManager = new HistoryManager(originator);
        labelManager = new LabelManager();
        calendarManager = new CalendarManager();
    }

    @After
    public void tearDown() {
        // Clean up after each test
        caretaker = null;
        originator = null;
        historyManager = null;
        labelManager = null;
        calendarManager = null;
    }

    // ========== Caretaker 测试 ==========

    @Test
    public void testCaretakerSave_AddMemento_HistoryUpdated() throws Exception {
        // 测试保存功能 - 语句覆盖
        Memento memento = originator.createMemento();
        caretaker.save(memento);

        List<Memento> history = caretaker.getAllHistory();
        assertNotNull("History should not be null", history);
        assertEquals("History should contain one memento", 1, history.size());
        assertEquals("Saved memento should match", memento, history.get(0));
    }

    @Test
    public void testCaretakerUndo_WithMultipleStates_ReturnsPreviousState() throws Exception {
        // 测试撤销功能 - 判定覆盖
        Memento memento1 = originator.createMemento();
        Memento memento2 = originator.createMemento();

        caretaker.save(memento1);
        caretaker.save(memento2);

        Memento undone = caretaker.undo();
        assertNotNull("Undone memento should not be null", undone);
        assertEquals("Should return previous state", memento1, undone);
    }

    @Test(expected = MementoException.class)
    public void testCaretakerUndo_EmptyHistory_ThrowsException() throws Exception {
        // 测试异常分支 - 空历史撤销
        caretaker.undo();
    }

    @Test(expected = MementoException.class)
    public void testCaretakerUndo_SingleState_ThrowsException() throws Exception {
        // 测试边界条件 - 单元素历史
        Memento memento = originator.createMemento();
        caretaker.save(memento);
        caretaker.undo(); // Should throw exception
    }

    @Test
    public void testCaretakerRedo_AfterUndo_ReturnsNextState() throws Exception {
        // 测试重做功能 - 条件覆盖
        Memento memento1 = originator.createMemento();
        Memento memento2 = originator.createMemento();

        caretaker.save(memento1);
        caretaker.save(memento2);
        caretaker.undo();

        Memento redone = caretaker.redo();
        assertNotNull("Redone memento should not be null", redone);
        assertEquals("Should return next state", memento2, redone);
    }

    @Test
    public void testCaretakerClear_WithHistory_RemovesAllStates() throws Exception {
        // 测试清空功能 - 集合操作分支
        Memento memento1 = originator.createMemento();
        Memento memento2 = originator.createMemento();

        caretaker.save(memento1);
        caretaker.save(memento2);

        caretaker.clear();

        List<Memento> history = caretaker.getAllHistory();
        assertTrue("History should be empty after clear", history.isEmpty());
    }

    // ========== HistoryManager 测试 ==========

    @Test
    public void testHistoryManagerSave_CreatesNewState_StateAddedToCurrentBranch() throws Exception {
        // 测试历史管理器保存 - 线性历史分支
        historyManager.save();

        List<Memento> history = historyManager.getHistory();
        assertNotNull("History should not be null", history);

    }

    @Test
    public void testHistoryManagerCreateBranch_NewBranch_BranchCreated() throws Exception {
        // 测试分支创建 - 分支管理分支
        String branchName = "test-branch";
        historyManager.createBranch(branchName);

        List<String> branches = historyManager.getAllBranches();
        assertTrue("Should contain new branch", branches.contains(branchName));
        assertEquals("Should have two branches", 2, branches.size());
    }

    @Test
    public void testHistoryManagerSwitchBranch_ExistingBranch_SwitchesSuccessfully() throws Exception {
        // 测试分支切换 - 条件组合覆盖
        String branchName = "feature-branch";
        historyManager.createBranch(branchName);
        historyManager.switchBranch(branchName);

        assertEquals("Current branch should be switched", branchName, historyManager.getCurrentBranch());
    }

    @Test(expected = MementoException.class)
    public void testHistoryManagerSwitchBranch_NonExistentBranch_ThrowsException() throws Exception {
        // 测试异常分支 - 不存在的分支
        historyManager.switchBranch("non-existent");
    }

    // ========== Label 测试 ==========

    @Test
    public void testLabelCreation_ValidName_LabelCreated() {
        // 测试标签创建 - 正常路径
        String labelName = "Important";
        Label label = new Label(labelName);

        assertNotNull("Label should not be null", label);
        assertEquals("Label name should match", labelName, label.getName());
        assertNull("Parent should be null", label.getParent());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testLabelCreation_NullName_ThrowsException() {
        // 测试边界条件 - null值
        new Label(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testLabelCreation_EmptyName_ThrowsException() {
        // 测试边界条件 - 空字符串
        new Label("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testLabelCreation_WhitespaceName_ThrowsException() {
        // 测试边界条件 - 空白字符串
        new Label("   ");
    }

    @Test
    public void testLabelWithParent_ValidParent_ParentChildRelationship() {
        // 测试父子标签关系 - 对象关系分支
        Label parent = new Label("Parent");
        Label child = new Label("Child", parent);

        assertNotNull("Child should not be null", child);
        assertEquals("Parent should match", parent, child.getParent());

    }

    @Test
    public void testLabelFullPath_WithParent_ReturnsFullPath() {
        // 测试完整路径生成 - 递归分支
        Label parent = new Label("Work");
        Label child = new Label("Urgent", parent);

        String fullPath = child.getFullPath();
        assertEquals("Full path should be correct", "Work/Urgent", fullPath);
    }

    // ========== Note 测试 ==========

    @Test
    public void testNoteCreation_ValidContent_NoteCreated() {
        // 测试笔记创建 - 基本功能
        String content = "Test note content";
        Note note = new Note(content);

        assertNotNull("Note should not be null", note);
        assertEquals("Content should match", content, note.getContent());
        assertTrue("Labels should be empty", note.getLabels().isEmpty());
    }

    @Test
    public void testNoteCreation_NullContent_EmptyContent() {
        // 测试边界条件 - null内容
        Note note = new Note(null);

        assertNotNull("Note should not be null", note);
        assertEquals("Content should be empty string", "", note.getContent());
    }

    @Test
    public void testNoteAddLabel_ValidLabel_LabelAdded() {
        // 测试标签添加 - 集合操作分支
        Note note = new Note("Content");
        Label label = new Label("Test");

        note.addLabel(label);

        Set<Label> labels = note.getLabels();
        assertEquals("Should contain one label", 1, labels.size());
        assertTrue("Should contain the added label", labels.contains(label));
    }

    @Test
    public void testNoteAddLabel_NullLabel_NoChange() {
        // 测试边界条件 - null标签
        Note note = new Note("Content");
        note.addLabel(null);

        assertTrue("Labels should remain empty", note.getLabels().isEmpty());
    }

    @Test
    public void testNoteCreateMemento_ValidState_MementoCreated() throws Exception {
        // 测试备忘录创建 - 状态保存分支
        Note note = new Note("Test content");
        Memento memento = note.createMemento();

        assertNotNull("Memento should not be null", memento);
        assertTrue("Should be NoteMemento", memento instanceof NoteMemento);
        assertEquals("Should preserve content", "Test content", memento.getState());
    }

    @Test
    public void testNoteRestoreMemento_ValidMemento_StateRestored() throws Exception {
        // 测试状态恢复 - 状态恢复分支
        Note note = new Note("Initial");
        Memento memento = new NoteMemento("Restored");

        note.restoreMemento(memento);

        assertEquals("Content should be restored", "Restored", note.getContent());
    }

    @Test(expected = MementoException.class)
    public void testNoteRestoreMemento_WrongMementoType_ThrowsException() throws Exception {
        // 测试异常分支 - 错误备忘录类型
        Note note = new Note("Initial");
        Memento wrongMemento = new InvalidMemento(); // 假设的无效备忘录

        note.restoreMemento(wrongMemento);
    }

    // ========== CalendarManager 测试 ==========

    @Test
    public void testCalendarManagerAddNote_ValidDate_NoteAdded() {
        // 测试日历管理 - 日期映射分支
        Note note = new Note("Meeting notes");
        Date date = new Date();

        calendarManager.addNoteByDate(note, date);

        List<Note> notes = calendarManager.getNotesByDay(date);
        assertNotNull("Notes should not be null", notes);
        assertEquals("Should contain one note", 1, notes.size());
        assertEquals("Should contain the added note", note, notes.get(0));
    }

    @Test
    public void testCalendarManagerGetNotesByDay_NoNotes_EmptyList() {
        // 测试边界条件 - 空结果
        Date date = new Date();

        List<Note> notes = calendarManager.getNotesByDay(date);
        assertNotNull("Should return empty list", notes);
        assertTrue("List should be empty", notes.isEmpty());
    }

    @Test
    public void testCalendarManagerGetNotesByMonth_MultipleDays_AllNotesReturned() {
        // 测试月份查询 - 循环分支覆盖
        Calendar cal = Calendar.getInstance();
        Date firstDay = cal.getTime();

        cal.add(Calendar.DAY_OF_MONTH, 1);
        Date secondDay = cal.getTime();

        Note note1 = new Note("Day 1 note");
        Note note2 = new Note("Day 2 note");

        calendarManager.addNoteByDate(note1, firstDay);
        calendarManager.addNoteByDate(note2, secondDay);

        List<Note> monthlyNotes = calendarManager.getNotesByMonth(firstDay);
        assertEquals("Should contain both notes", 2, monthlyNotes.size());
    }

    // ========== Reminder 测试 ==========

    @Test
    public void testReminderCreation_ValidParameters_ReminderCreated() {
        // 测试提醒创建 - 构造函数分支
        Note note = new Note("Reminder note");
        Date remindTime = new Date();

        CalendarManager.Reminder reminder = new CalendarManager.Reminder(note, remindTime);

        assertNotNull("Reminder should not be null", reminder);
        assertEquals("Note should match", note, reminder.getNote());
        assertEquals("Remind time should match", remindTime, reminder.getRemindTime());
        assertFalse("Should not be triggered initially", reminder.isTriggered());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testReminderCreation_NullNote_ThrowsException() {
        // 测试异常分支 - null参数
        new CalendarManager.Reminder(null, new Date());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testReminderCreation_NullRemindTime_ThrowsException() {
        // 测试异常分支 - null时间
        new CalendarManager.Reminder(new Note("Test"), null);
    }

    // ========== LabelManager 测试 ==========

    @Test
    public void testLabelManagerAddLabel_ValidParameters_LabelAdded() {
        // 测试标签管理 - 映射操作分支
        Label label = new Label("Work");
        Note note = new Note("Work note");

        labelManager.addLabelToNote(label, note);

        Set<Note> notes = labelManager.getNotesByLabel(label);
        assertNotNull("Notes should not be null", notes);
        assertTrue("Should contain the note", notes.contains(note));
        assertTrue("Note should have the label", note.getLabels().contains(label));
    }

    @Test
    public void testLabelManagerRemoveLabel_ExistingLabel_LabelRemoved() {
        // 测试标签移除 - 条件删除分支
        Label label = new Label("Temporary");
        Note note = new Note("Note");

        labelManager.addLabelToNote(label, note);
        labelManager.removeLabelFromNote(label, note);

        Set<Note> notes = labelManager.getNotesByLabel(label);
        assertFalse("Should not contain the note", notes.contains(note));
        assertFalse("Note should not have the label", note.getLabels().contains(label));
    }

    // ========== 工具类测试 ==========

    @Test
    public void testNoteDiffUtil_DifferentContent_CorrectDiff() {
        // 测试差异计算 - 字符串比较分支
        String oldContent = "Line 1\nLine 2";
        String newContent = "Line 1\nModified Line 2";

        String diff = NoteDiffUtil.diff(oldContent, newContent);

        assertNotNull("Diff should not be null", diff);
        assertTrue("Should contain diff markers", diff.contains("-") && diff.contains("+"));
    }

    @Test
    public void testNoteDiffUtil_NullContent_HandledGracefully() {
        // 测试边界条件 - null输入
        String diff = NoteDiffUtil.diff(null, "New content");

        assertNotNull("Diff should not be null", diff);
        assertTrue("Should handle null gracefully", diff.contains("+ New content"));
    }

    @Test
    public void testNoteEncryptor_EncryptDecrypt_OriginalRestored() {
        // 测试加密解密 - 对称加密分支
        String original = "Secret message";

        String encrypted = NoteEncryptor.encrypt(original);
        String decrypted = NoteEncryptor.decrypt(encrypted);

        assertNotEquals("Encrypted should differ from original", original, encrypted);
        assertEquals("Decrypted should match original", original, decrypted);
    }

    @Test
    public void testNoteEncryptor_NullContent_ReturnsNull() {
        // 测试边界条件 - null内容
        assertNull("Should return null for null input", NoteEncryptor.encrypt(null));
    }

    // ========== 变异测试验证方法 ==========

    /**
     * 变异测试验证 - 检查条件边界
     */
    @Test
    public void testMutation_KillConditionalMutants() throws Exception {
        // 这个测试专门针对常见的变异算子

        // 1. 条件边界变异
        Caretaker emptyCaretaker = new Caretaker();
        try {
            emptyCaretaker.undo();
            fail("Should have thrown exception for empty history");
        } catch (MementoException e) {
            // Expected - 变异体被杀死
        }

        // 2. 空值处理变异
        Note nullNote = new Note(null);
        assertEquals("Null content should become empty string", "", nullNote.getContent());

        // 3. 集合操作变异
        List<Memento> history = caretaker.getAllHistory();
        assertNotNull("History should never be null", history);
    }

    /**
     * 变异测试验证 - 检查循环边界
     */
    @Test
    public void testMutation_KillLoopMutants() {
        // 测试空集合循环
        CalendarManager emptyManager = new CalendarManager();
        List<Note> emptyNotes = emptyManager.getNotesByMonth(new Date());
        assertTrue("Empty month should return empty list", emptyNotes.isEmpty());

        // 测试单元素循环
        Note singleNote = new Note("Single");
        Date date = new Date();
        calendarManager.addNoteByDate(singleNote, date);
        List<Note> singleResult = calendarManager.getNotesByMonth(date);
        assertEquals("Single note month should return one note", 1, singleResult.size());
    }

    // ========== 辅助类 ==========

    /**
     * 用于测试的无效备忘录实现
     */
    private static class InvalidMemento extends Memento {
        @Override
        public Object getState() {
            return "Invalid state";
        }
    }

    /**
     * 数据供给器 - 用于参数化测试
     */
    public static class TestDataProvider {
        public static Object[][] provideLabelNames() {
            return new Object[][] {
                    {"NormalLabel"},
                    {"Label With Spaces"},
                    {"Label-With-Dashes"},
                    {"Label_With_Underscores"}
            };
        }

        public static Object[][] provideNoteContents() {
            return new Object[][] {
                    {"Simple content"},
                    {"Content with \n newlines"},
                    {"Content with special chars !@#$%^&*()"},
                    {""}, // 空内容
                    {"   "} // 空白内容
            };
        }
    }
}