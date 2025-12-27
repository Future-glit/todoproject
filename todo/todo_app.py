import tkinter as tk
from tkinter import simpledialog, messagebox
import json
import os

class TodoApp:
    def __init__(self, root):
        self.root = root
        self.root.title("To-Do List App")
        self.root.geometry("500x600")
        self.root.configure(bg="#f0f0f0")
        
        self.data_file = "tasks.json"
        self.tasks = self.load_tasks()
        
        # Title Label
        title_label = tk.Label(root, text="📝 My To-Do List", font=("Helvetica", 20, "bold"), bg="#f0f0f0", fg="#333")
        title_label.pack(pady=10)
        
        # Frame for input
        input_frame = tk.Frame(root, bg="#f0f0f0")
        input_frame.pack(pady=10, padx=10, fill="x")
        
        self.entry = tk.Entry(input_frame, font=("Helvetica", 12), width=35, relief="flat", bd=2)
        self.entry.pack(side="left", padx=5)
        self.entry.bind("<Return>", lambda event: self.add_task())
        
        add_btn = tk.Button(input_frame, text="Add", command=self.add_task, bg="#4CAF50", fg="white", font=("Helvetica", 10, "bold"), relief="flat", padx=15)
        add_btn.pack(side="left", padx=5)
        
        # Listbox with scrollbar
        list_frame = tk.Frame(root, bg="#f0f0f0")
        list_frame.pack(pady=10, padx=10, fill="both", expand=True)
        
        scrollbar = tk.Scrollbar(list_frame)
        scrollbar.pack(side="right", fill="y")
        
        self.task_listbox = tk.Listbox(list_frame, font=("Helvetica", 11), relief="flat", bg="white", yscrollcommand=scrollbar.set, height=15)
        self.task_listbox.pack(side="left", fill="both", expand=True)
        scrollbar.config(command=self.task_listbox.yview)
        
        # Buttons frame
        btn_frame = tk.Frame(root, bg="#f0f0f0")
        btn_frame.pack(pady=10, padx=10, fill="x")
        
        delete_btn = tk.Button(btn_frame, text="Delete Selected", command=self.delete_task, bg="#f44336", fg="white", font=("Helvetica", 10, "bold"), relief="flat")
        delete_btn.pack(side="left", padx=5)
        
        complete_btn = tk.Button(btn_frame, text="Mark Complete", command=self.complete_task, bg="#2196F3", fg="white", font=("Helvetica", 10, "bold"), relief="flat")
        complete_btn.pack(side="left", padx=5)
        
        clear_btn = tk.Button(btn_frame, text="Clear All", command=self.clear_all, bg="#FF9800", fg="white", font=("Helvetica", 10, "bold"), relief="flat")
        clear_btn.pack(side="left", padx=5)
        
        self.refresh_listbox()
    
    def add_task(self):
        task = self.entry.get().strip()
        if task:
            self.tasks.append({"task": task, "completed": False})
            self.entry.delete(0, "end")
            self.save_tasks()
            self.refresh_listbox()
        else:
            messagebox.showwarning("Warning", "Please enter a task!")
    
    def delete_task(self):
        try:
            index = self.task_listbox.curselection()[0]
            del self.tasks[index]
            self.save_tasks()
            self.refresh_listbox()
        except IndexError:
            messagebox.showwarning("Warning", "Please select a task to delete!")
    
    def complete_task(self):
        try:
            index = self.task_listbox.curselection()[0]
            self.tasks[index]["completed"] = not self.tasks[index]["completed"]
            self.save_tasks()
            self.refresh_listbox()
        except IndexError:
            messagebox.showwarning("Warning", "Please select a task!")
    
    def clear_all(self):
        if messagebox.askyesno("Confirm", "Are you sure you want to clear all tasks?"):
            self.tasks = []
            self.save_tasks()
            self.refresh_listbox()
    
    def refresh_listbox(self):
        self.task_listbox.delete(0, "end")
        for task in self.tasks:
            prefix = "✓ " if task["completed"] else "○ "
            display_text = prefix + task["task"]
            self.task_listbox.insert("end", display_text)
    
    def save_tasks(self):
        with open(self.data_file, "w") as f:
            json.dump(self.tasks, f, indent=2)
    
    def load_tasks(self):
        if os.path.exists(self.data_file):
            try:
                with open(self.data_file, "r") as f:
                    return json.load(f)
            except:
                return []
        return []

if __name__ == "__main__":
    root = tk.Tk()
    app = TodoApp(root)
    root.mainloop()
