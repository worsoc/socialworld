/*
 * Social World
 * Copyright (C) 2015  Mathias Sikos
 * Written with the assistance of Claude (Anthropic), 2026
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://gnu.org>.
 */
package org.socialworld.datasource.mariaDB;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;


/**
 * The abstract class Table is the base class for access to a table of the MariaDB database.
 * Each table of the database has a subclass that names the table and its select lists
 * and holds the selected rows in its own arrays.
 *
 * The class provides
 *  - opening and closing the connection (ConnectionMariaDB),
 *  - select with a select list, a where clause and an order by (also distinct),
 *  - insert, update and delete with complete statements,
 *  - getNewID() for the next free ID of a table,
 *  - a simple lock with a locking ID (lock(), unlock()), so that only one caller uses the table at a time,
 *  - up to two primary key arrays (pk1, pk2) and the search for a row index by primary key.
 *
 * After every statement, executionWasSuccessful() and countAffectedRows() tell the result.
 *
 * @author Mathias Sikos
 */
public abstract class Table {

	public final  int 		SELECT_ALL_COLUMNS 	= 1;

	
		protected ConnectionMariaDB connection;
		protected int selectList;
		protected int rowCount;
		protected int rowsAffected;
		
		boolean isLocked = false;
		long lockingID = 1;
		
		protected int pk1[];
		protected int pk2[];
		

		public Table() {
			connection = ConnectionMariaDB.getInstance();
		}
		
		
		protected  abstract String getTableName();
		protected  abstract String getSelectList(int selectList);
		public abstract void select(String statement);
		
		public void close() {
			connection.close();
		}

		public void open() {
			connection = ConnectionMariaDB.getInstance();
		}

		public long lock() {
			if (isLocked) {
				return 0;
			}
			else {
				lockingID++;
				isLocked = true;
				return lockingID;
			}
		}
		
		protected long lockWithWait() {
			long lockingID = 0;
			int sleepMillis = 0;
			while (lockingID == 0) {
				lockingID = lock();
				if (lockingID == 0) {
					sleepMillis++;
					try {
						Thread.sleep(sleepMillis);
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
				}
			}
			return lockingID;
		}
		
		public boolean unlock(long lockingID) {
			if (lockingID == this.lockingID) {
				isLocked = false;
				return true;
			}
			else {
				return false;
			}
		}
		
		protected boolean isLocked() {
			return this.isLocked;
		}
		
		public boolean executionWasSuccessful() {
			return (rowsAffected >= 0);
		}
		
		public int countAffectedRows() {
			return rowsAffected;
		}

		public void select(int selectList) {
			select(selectList, "", "");
		}

		public void select(int selectList, String where_clause, String orderby) {
			select(false,  selectList,  where_clause,  orderby);
		}

		public void selectDistinct(int selectList, String where_clause, String orderby) {
			select(true,  selectList,  where_clause,  orderby);
		}

		private void select(boolean withDistinct, int selectList, String where_clause, String orderby) {
			String select;
			String count_select;
			String select_list;
			String from_clause;
			
			ResultSet rs;
			
			this.selectList = selectList;
			
			from_clause = " FROM " + getTableName();
			
			select_list = getSelectList(selectList);
			if (withDistinct) {
				count_select = "SELECT count(DISTINCT " + select_list +") " + from_clause + " " + where_clause ;
				select_list = "SELECT DISTINCT " + select_list  ;
			}
			else {
				count_select = "SELECT count(*) " + from_clause + " " + where_clause ;
				select_list = "SELECT " + select_list  ;
			}
			
			rs = connection.executeQuery(count_select);
			
			try 		{	
				if (rs.next())			rowCount = rs.getInt(1); 
			}
			catch (SQLException e) {
				e.printStackTrace();
				rowCount = -1 ;
				
				return;
			}

			try 		{	
				rs.close();
			}
			catch (SQLException e) {
				e.printStackTrace();
				return;
			}
		
			select = select_list + " " + from_clause  + " " + where_clause + " " + orderby;
			
			select(select);
		}
		
		protected int selectScalarInt(String completeSelect) {
			
			int result = 0;
			ResultSet rs;
			rs = connection.executeQuery(completeSelect);
			
			try 		{	
				if (rs.next())			result = rs.getInt(1); 
			}
			catch (SQLException e) {
				e.printStackTrace();
				rowCount = -1 ;
				
				return 0;
			}

			try 		{	
				rs.close();
			}
			catch (SQLException e) {
				e.printStackTrace();
				return 0;
			}
		
			return result;
		}

		public int rowCount() { return rowCount; }
		
		public int getNewID(String tableName, String idName) {
			String selectGetNewId = "SELECT IFNULL(max(" + idName + "), 0) + 1 FROM " + tableName;
			return selectScalarInt(selectGetNewId);
		}

		public int getNewID(String idName) {
			String selectGetNewId = "SELECT IFNULL(max(" + idName + "), 0) + 1 FROM " + getTableName();
			return selectScalarInt(selectGetNewId);
		}

		/**
		 * Inserts many rows in blocks of SqlRows.ROWS_PER_STATEMENT (save concept, step 2, 2026-11-29).
		 *
		 * @param columns the column list
		 * @param rows the value lists, built with SqlRows.row
		 * @param suffix e.g. SqlRows.onDuplicateKeyUpdate(...), empty for none
		 * @return the rows affected in all, -1 if a statement failed
		 */
		protected int insertRows(String columns, List<String> rows, String suffix) {
			int affected = 0;
			for (String statement : SqlRows.insertStatements(getTableName(), columns, rows, SqlRows.ROWS_PER_STATEMENT, suffix)) {
				insert(statement);
				if (rowsAffected < 0) return rowsAffected;
				affected += rowsAffected;
			}
			rowsAffected = affected;
			return affected;
		}

		/**
		 * Deletes the rows whose column has one of the IDs, in blocks (save concept, step 2, 2026-11-29).
		 *
		 * @return the rows affected in all, -1 if a statement failed
		 */
		protected int deleteRows(String column, List<Integer> ids) {
			int affected = 0;
			for (String statement : SqlRows.deleteStatements(getTableName(), column, ids, SqlRows.ROWS_PER_STATEMENT)) {
				delete(statement);
				if (rowsAffected < 0) return rowsAffected;
				affected += rowsAffected;
			}
			rowsAffected = affected;
			return affected;
		}

		protected void insert(String statement) {
			rowsAffected = connection.executeUpdate(statement);
		}
		
		protected void update(String statement) {
			rowsAffected = connection.executeUpdate(statement);
		}
		
		protected void delete(String statement) {
			rowsAffected = connection.executeUpdate(statement);
		}

		public void setPK1(int pk[]) {
			this.pk1 = pk;
		}
	
		public void setPK2(int pk[]) {
			this.pk2 = pk;
		}

		public int getIndexFor2PK(int pk1, int pk2) {
			int size;
			int index;
			
			size = this.pk1.length;
			
			for (index = 0; index < size; index++) {
				if (this.pk1[index] == pk1 &  this.pk2[index] == pk2 ) return index;
			}
			
			return -1;
		}

		public int[] getAllPK2ForPK1(int pk1) {
			int size;
			int index;
			
			int result[];
			int count = 0;
			int indexResult = 0;
			
			size = this.pk1.length;
			
			for (index = 0; index < size; index++) {
				if (this.pk1[index] == pk1) count++;
			}
			
			result = new int[count];
			for (index = 0; index < size; index++) {
				if (this.pk1[index] == pk1) {
					result[indexResult] = this.pk2[index];
					indexResult++;
				}
			}
			
			return result;
		}

		public int[] getAllPK1() {
			int size;
			int index;
			
			int result[];
			
			size = this.pk1.length;
			
			result = new int[size];
			for (index = 0; index < size; index++) {
					result[index] = this.pk1[index];
			}
			
			return result;
		}


		public int getIndexFor1PK(int pk1) {
			int size;
			int index;
			
			size = this.pk1.length;
			
			for (index = 0; index < size; index++) {
				if (this.pk1[index] == pk1) return index;
			}
			
			return -1;
		}	
		
		public void clear() {
			String statement 	= "DELETE FROM " + getTableName();
			delete(statement);
		}

		
		
}
